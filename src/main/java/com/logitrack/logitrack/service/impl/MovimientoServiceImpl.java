package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.request.DetalleMovimientoRequestDto;
import com.logitrack.logitrack.dto.request.MovimientoRequestDto;
import com.logitrack.logitrack.dto.response.MovimientoResponseDto;
import com.logitrack.logitrack.exception.BadRequestException;
import com.logitrack.logitrack.mapper.InventarioMapper;
import com.logitrack.logitrack.mapper.MovimientoMapper;
import com.logitrack.logitrack.model.*;
import com.logitrack.logitrack.model.enums.Rol;
import com.logitrack.logitrack.model.enums.TipoMovimiento;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.repository.*;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.AuditoriaService;
import com.logitrack.logitrack.service.MovimientoService;
import com.logitrack.logitrack.util.JsonUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;
    private final InventarioRepository inventarioRepository;
    private final ProductoRepository productoRepository;
    private final BodegaRepository bodegaRepository;
    private final UsuarioBodegaRepository usuarioBodegaRepository;
    private final MovimientoMapper movimientoMapper;
    private final InventarioMapper inventarioMapper;
    private final AuditoriaService auditoriaService;
    private final UsuarioAutenticado usuarioAutenticado;
    private final JsonUtil jsonUtil;

    // Registra un movimiento y actualiza las existencias.
    @Override
    public MovimientoResponseDto registrar(
            MovimientoRequestDto dto, String correoUsuario) {

        Usuario usuario = usuarioAutenticado.obtener();

        if (!usuario.getCorreo().equals(correoUsuario)) {
            throw new AccessDeniedException(
                    "El usuario no coincide con el usuario autenticado");
        }

        if (usuario.getRol() != Rol.EMPLEADO) {
            throw new AccessDeniedException(
                    "Solo los empleados pueden registrar movimientos");
        }

        validarDetalles(dto.detalles());

        if (dto.tipo() == null) {
            throw new BadRequestException(
                    "El tipo de movimiento es obligatorio");
        }

        Long bodegaEmpleadoId = obtenerBodegaEmpleado(usuario);

        Bodega origen = null;
        Bodega destino = null;

        switch (dto.tipo()) {

            case ENTRADA -> {

                if (dto.bodegaDestinoId() != null) {
                    throw new BadRequestException(
                            "La entrada no requiere una bodega destino");
                }

                destino = buscarBodegaConBloqueo(bodegaEmpleadoId);
            }

            case SALIDA -> {

                if (dto.bodegaDestinoId() != null) {
                    throw new BadRequestException(
                            "La salida no requiere una bodega destino");
                }

                origen = buscarBodegaConBloqueo(bodegaEmpleadoId);
            }

            case TRANSFERENCIA -> {

                Long destinoId = dto.bodegaDestinoId();

                if (destinoId == null) {
                    throw new BadRequestException(
                            "Debe indicar la bodega destino");
                }

                if (bodegaEmpleadoId.equals(destinoId)) {
                    throw new BadRequestException(
                            "Las bodegas de origen y destino deben ser distintas");
                }

                Bodega primera = buscarBodegaConBloqueo(
                        Math.min(bodegaEmpleadoId, destinoId));

                Bodega segunda = buscarBodegaConBloqueo(
                        Math.max(bodegaEmpleadoId, destinoId));

                if (primera.getId().equals(bodegaEmpleadoId)) {
                    origen = primera;
                    destino = segunda;
                } else {
                    origen = segunda;
                    destino = primera;
                }
            }
        }

        long cantidadTotal = dto.detalles().stream()
                .mapToLong(DetalleMovimientoRequestDto::cantidad)
                .sum();

        if (destino != null) {
            validarCapacidad(destino, cantidadTotal);
        }

        Movimiento movimiento = new Movimiento();

        movimiento.setTipo(dto.tipo());
        movimiento.setUsuario(usuario);
        movimiento.setBodegaOrigen(origen);
        movimiento.setBodegaDestino(destino);
        movimiento.setObservacion(dto.observacion());

        Movimiento movimientoGuardado =
                movimientoRepository.saveAndFlush(movimiento);

        List<DetalleMovimiento> detalles = new ArrayList<>();

        for (DetalleMovimientoRequestDto detalleDto : dto.detalles()) {

            Producto producto = productoRepository
                    .findById(detalleDto.productoId())
                    .orElseThrow(() -> new EntityNotFoundException(
                            "Producto no encontrado"));

            Integer cantidad = detalleDto.cantidad();

            if (origen != null) {
                restarInventario(producto, origen, cantidad, usuario);
            }

            if (destino != null) {
                sumarInventario(producto, destino, cantidad, usuario);
            }

            DetalleMovimiento detalle = new DetalleMovimiento();

            detalle.setMovimiento(movimientoGuardado);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);

            DetalleMovimiento detalleGuardado =
                    detalleMovimientoRepository.save(detalle);

            detalles.add(detalleGuardado);

            auditoriaService.registrar(
                    TipoOperacionAuditoria.INSERT,
                    usuario,
                    "DetalleMovimiento",
                    detalleGuardado.getId(),
                    null,
                    jsonUtil.convertir(
                            movimientoMapper.toDetalleResponse(detalleGuardado))
            );
        }

        MovimientoResponseDto respuesta =
                movimientoMapper.toResponse(
                        movimientoGuardado, detalles);

        auditoriaService.registrar(
                TipoOperacionAuditoria.INSERT,
                usuario,
                "Movimiento",
                movimientoGuardado.getId(),
                null,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Consulta los movimientos disponibles para el usuario.
    @Override
    public List<MovimientoResponseDto> listar() {

        Usuario usuario = usuarioAutenticado.obtener();

        if (usuario.getRol() == Rol.ADMIN) {

            return movimientoRepository.findAll().stream()
                    .map(this::obtenerRespuesta)
                    .toList();
        }

        Long bodegaId = obtenerBodegaEmpleado(usuario);

        return movimientoRepository
                .findByBodegaOrigenIdOrBodegaDestinoId(
                        bodegaId, bodegaId)
                .stream()
                .map(this::obtenerRespuesta)
                .toList();
    }

    // Busca un movimiento segun los permisos del usuario.
    @Override
    public MovimientoResponseDto buscarPorId(Long id) {

        Usuario usuario = usuarioAutenticado.obtener();

        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Movimiento no encontrado"));

        if (usuario.getRol() == Rol.EMPLEADO) {

            Long bodegaId = obtenerBodegaEmpleado(usuario);

            if (!perteneceABodega(movimiento, bodegaId)) {
                throw new AccessDeniedException(
                        "No tienes acceso a este movimiento");
            }
        }

        return obtenerRespuesta(movimiento);
    }

    // Consulta los movimientos relacionados con una bodega.
    @Override
    public List<MovimientoResponseDto> listarPorBodega(Long bodegaId) {

        Usuario usuario = usuarioAutenticado.obtener();

        if (usuario.getRol() == Rol.EMPLEADO
                && !obtenerBodegaEmpleado(usuario).equals(bodegaId)) {

            throw new AccessDeniedException(
                    "No tienes acceso a esta bodega");
        }

        if (!bodegaRepository.existsById(bodegaId)) {
            throw new EntityNotFoundException(
                    "Bodega no encontrada");
        }

        return movimientoRepository
                .findByBodegaOrigenIdOrBodegaDestinoId(
                        bodegaId, bodegaId)
                .stream()
                .map(this::obtenerRespuesta)
                .toList();
    }

    // Consulta los movimientos dentro de un rango de fechas.
    @Override
    public List<MovimientoResponseDto> listarPorFechas(
            LocalDateTime inicio, LocalDateTime fin) {

        Usuario usuario = usuarioAutenticado.obtener();

        if (inicio == null || fin == null || inicio.isAfter(fin)) {
            throw new BadRequestException(
                    "El rango de fechas no es valido");
        }

        List<Movimiento> movimientos =
                movimientoRepository.findByFechaBetween(inicio, fin);

        if (usuario.getRol() == Rol.ADMIN) {

            return movimientos.stream()
                    .map(this::obtenerRespuesta)
                    .toList();
        }

        Long bodegaId = obtenerBodegaEmpleado(usuario);

        return movimientos.stream()
                .filter(movimiento ->
                        perteneceABodega(movimiento, bodegaId))
                .map(this::obtenerRespuesta)
                .toList();
    }

    // Valida los productos y cantidades del movimiento.
    private void validarDetalles(
            List<DetalleMovimientoRequestDto> detalles) {

        if (detalles == null || detalles.isEmpty()) {
            throw new BadRequestException(
                    "Debe incluir al menos un producto");
        }

        Set<Long> productos = new HashSet<>();

        for (DetalleMovimientoRequestDto detalle : detalles) {

            if (detalle == null
                    || detalle.productoId() == null
                    || detalle.productoId() <= 0
                    || detalle.cantidad() == null
                    || detalle.cantidad() <= 0) {

                throw new BadRequestException(
                        "Los productos y cantidades deben ser validos");
            }

            if (!productos.add(detalle.productoId())) {

                throw new BadRequestException(
                        "No se puede repetir un producto en el mismo movimiento");
            }
        }
    }

    // Obtiene la bodega asignada al empleado.
    private Long obtenerBodegaEmpleado(Usuario usuario) {

        UsuarioBodega asignacion = usuarioBodegaRepository
                .findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException(
                        "El empleado no tiene una bodega asignada"));

        return asignacion.getBodega().getId();
    }

    // Busca y bloquea una bodega durante el movimiento.
    private Bodega buscarBodegaConBloqueo(Long id) {

        return bodegaRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bodega no encontrada"));
    }

    // Comprueba la capacidad disponible de una bodega.
    private void validarCapacidad(Bodega bodega, long cantidad) {

        long unidadesAlmacenadas =
                inventarioRepository.sumarCantidadPorBodega(
                        bodega.getId());

        long capacidadDisponible =
                bodega.getCapacidad() - unidadesAlmacenadas;

        if (cantidad > capacidadDisponible) {
            throw new BadRequestException(
                    "La bodega no tiene suficiente capacidad disponible");
        }
    }

    // Aumenta las existencias de un producto.
    private void sumarInventario(
            Producto producto, Bodega bodega,
            Integer cantidad, Usuario usuario) {

        Inventario inventario = inventarioRepository
                .findByProductoIdAndBodegaId(
                        producto.getId(), bodega.getId())
                .orElse(null);

        boolean nuevo = inventario == null;

        String valoresAnteriores = null;

        if (nuevo) {

            inventario = new Inventario();

            inventario.setProducto(producto);
            inventario.setBodega(bodega);
            inventario.setCantidad(0);

        } else {

            valoresAnteriores = jsonUtil.convertir(
                    inventarioMapper.toResponse(inventario));
        }

        inventario.setCantidad(
                inventario.getCantidad() + cantidad);

        Inventario inventarioGuardado =
                inventarioRepository.saveAndFlush(inventario);

        auditoriaService.registrar(
                nuevo ? TipoOperacionAuditoria.INSERT
                        : TipoOperacionAuditoria.UPDATE,
                usuario,
                "Inventario",
                inventarioGuardado.getId(),
                valoresAnteriores,
                jsonUtil.convertir(
                        inventarioMapper.toResponse(inventarioGuardado))
        );
    }

    // Disminuye las existencias de un producto.
    private void restarInventario(
            Producto producto, Bodega bodega,
            Integer cantidad, Usuario usuario) {

        Inventario inventario = inventarioRepository
                .findByProductoIdAndBodegaId(
                        producto.getId(), bodega.getId())
                .orElseThrow(() -> new BadRequestException(
                        "El producto no tiene existencias en esta bodega"));

        if (inventario.getCantidad() < cantidad) {
            throw new BadRequestException(
                    "Stock insuficiente para el producto: "
                            + producto.getNombre());
        }

        String valoresAnteriores = jsonUtil.convertir(
                inventarioMapper.toResponse(inventario));

        inventario.setCantidad(
                inventario.getCantidad() - cantidad);

        Inventario inventarioActualizado =
                inventarioRepository.saveAndFlush(inventario);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                usuario,
                "Inventario",
                inventarioActualizado.getId(),
                valoresAnteriores,
                jsonUtil.convertir(
                        inventarioMapper.toResponse(inventarioActualizado))
        );
    }

    // Comprueba si un movimiento esta relacionado con una bodega.
    private boolean perteneceABodega(
            Movimiento movimiento, Long bodegaId) {

        return (movimiento.getBodegaOrigen() != null
                && movimiento.getBodegaOrigen().getId().equals(bodegaId))

                || (movimiento.getBodegaDestino() != null
                && movimiento.getBodegaDestino().getId().equals(bodegaId));
    }

    // Obtiene el movimiento con sus productos y cantidades.
    private MovimientoResponseDto obtenerRespuesta(
            Movimiento movimiento) {

        List<DetalleMovimiento> detalles =
                detalleMovimientoRepository.findByMovimientoId(
                        movimiento.getId());

        return movimientoMapper.toResponse(movimiento, detalles);
    }
}