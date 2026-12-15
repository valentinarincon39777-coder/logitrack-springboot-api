package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.request.BodegaRequestDto;
import com.logitrack.logitrack.dto.response.BodegaResponseDto;
import com.logitrack.logitrack.dto.response.BodegaDestinoResponseDto;
import com.logitrack.logitrack.exception.BadRequestException;
import com.logitrack.logitrack.mapper.BodegaMapper;
import com.logitrack.logitrack.model.Bodega;
import com.logitrack.logitrack.model.Ciudad;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.UsuarioBodega;
import com.logitrack.logitrack.model.enums.EstadoUsuario;
import com.logitrack.logitrack.model.enums.Rol;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.repository.BodegaRepository;
import com.logitrack.logitrack.repository.CiudadRepository;
import com.logitrack.logitrack.repository.InventarioRepository;
import com.logitrack.logitrack.repository.MovimientoRepository;
import com.logitrack.logitrack.repository.UsuarioBodegaRepository;
import com.logitrack.logitrack.repository.UsuarioRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.AuditoriaService;
import com.logitrack.logitrack.service.BodegaService;
import com.logitrack.logitrack.util.JsonUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(isolation = Isolation.READ_COMMITTED)
public class BodegaServiceImpl implements BodegaService {

    private final BodegaRepository bodegaRepository;
    private final CiudadRepository ciudadRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioBodegaRepository usuarioBodegaRepository;
    private final InventarioRepository inventarioRepository;
    private final MovimientoRepository movimientoRepository;
    private final BodegaMapper bodegaMapper;
    private final AuditoriaService auditoriaService;
    private final UsuarioAutenticado usuarioAutenticado;
    private final JsonUtil jsonUtil;

    // Registra una nueva bodega.
    @Override
    public BodegaResponseDto guardar(BodegaRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Ciudad ciudad = ciudadRepository.findById(dto.ciudadId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ciudad no encontrada"));

        if (dto.capacidad() == null || dto.capacidad() <= 0) {
            throw new BadRequestException(
                    "La capacidad debe ser mayor que cero");
        }

        if (dto.encargadoId() != null) {
            throw new BadRequestException(
                    "Primero debe crear la bodega y asignarle empleados");
        }

        Bodega bodega = bodegaMapper.toEntity(dto, ciudad, null);

        Bodega bodegaGuardada = bodegaRepository.save(bodega);

        BodegaResponseDto respuesta =
                bodegaMapper.toResponse(bodegaGuardada);

        auditoriaService.registrar(
                TipoOperacionAuditoria.INSERT,
                usuario,
                "Bodega",
                bodegaGuardada.getId(),
                null,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Consulta las bodegas disponibles para el usuario.
    @Override
    public List<BodegaResponseDto> listar() {

        Usuario usuario = usuarioAutenticado.obtener();

        if (usuario.getRol() == Rol.ADMIN) {

            return bodegaRepository.findAll().stream()
                    .map(bodegaMapper::toResponse)
                    .toList();
        }

        UsuarioBodega asignacion = usuarioBodegaRepository
                .findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException(
                        "El empleado no tiene una bodega asignada"));

        return List.of(
                bodegaMapper.toResponse(asignacion.getBodega())
        );
    }

    // Busca una bodega segun los permisos del usuario.
    @Override
    public BodegaResponseDto buscarPorId(Long id) {

        Usuario usuario = usuarioAutenticado.obtener();

        if (usuario.getRol() == Rol.EMPLEADO) {

            UsuarioBodega asignacion = usuarioBodegaRepository
                    .findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new AccessDeniedException(
                            "El empleado no tiene una bodega asignada"));

            if (!asignacion.getBodega().getId().equals(id)) {
                throw new AccessDeniedException(
                        "No tienes acceso a esta bodega");
            }
        }

        Bodega bodega = bodegaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bodega no encontrada"));

        return bodegaMapper.toResponse(bodega);
    }

    // Consulta las bodegas de una ciudad.
    @Override
    public List<BodegaResponseDto> listarPorCiudad(Long ciudadId) {

        usuarioAutenticado.obtenerAdmin();

        if (!ciudadRepository.existsById(ciudadId)) {
            throw new EntityNotFoundException(
                    "Ciudad no encontrada");
        }

        return bodegaRepository.findByCiudadId(ciudadId)
                .stream()
                .map(bodegaMapper::toResponse)
                .toList();
    }

    // Lista las bodegas disponibles como destino de una transferencia.
    @Override
    public List<BodegaDestinoResponseDto> listarDestinos() {

        Usuario usuario = usuarioAutenticado.obtener();

        if (usuario.getRol() != Rol.EMPLEADO) {
            throw new AccessDeniedException(
                    "Solo los empleados pueden consultar destinos de transferencia");
        }

        Long bodegaOrigenId = usuarioBodegaRepository
                .findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException(
                        "El empleado no tiene una bodega asignada"))
                .getBodega()
                .getId();

        return bodegaRepository.findAll()
                .stream()
                .filter(bodega -> !bodega.getId().equals(bodegaOrigenId))
                .map(bodega -> new BodegaDestinoResponseDto(
                        bodega.getId(),
                        bodega.getNombre()))
                .toList();
    }

    // Actualiza los datos y el encargado de una bodega.
    @Override
    public BodegaResponseDto actualizar(
            Long id, BodegaRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Bodega bodega = bodegaRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bodega no encontrada"));

        Ciudad ciudad = ciudadRepository.findById(dto.ciudadId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Ciudad no encontrada"));

        if (dto.capacidad() == null || dto.capacidad() <= 0) {
            throw new BadRequestException(
                    "La capacidad debe ser mayor que cero");
        }

        Long unidadesAlmacenadas =
                inventarioRepository.sumarCantidadPorBodega(id);

        if (dto.capacidad() < unidadesAlmacenadas) {

            throw new BadRequestException(
                    "La capacidad no puede ser menor a las unidades almacenadas");
        }

        Usuario encargado = validarEncargado(dto.encargadoId(), id);

        String valoresAnteriores = jsonUtil.convertir(
                bodegaMapper.toResponse(bodega)
        );

        bodegaMapper.actualizarEntidad(
                bodega, dto, ciudad, encargado);

        Bodega bodegaActualizada = bodegaRepository.save(bodega);

        BodegaResponseDto respuesta =
                bodegaMapper.toResponse(bodegaActualizada);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                usuario,
                "Bodega",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Elimina una bodega sin registros asociados.
    @Override
    public void eliminar(Long id) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Bodega bodega = bodegaRepository.buscarPorIdConBloqueo(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Bodega no encontrada"));

        if (usuarioBodegaRepository.existsByBodegaId(id)) {

            throw new BadRequestException(
                    "La bodega tiene empleados asignados");
        }

        if (inventarioRepository.existsByBodegaId(id)) {

            throw new BadRequestException(
                    "La bodega tiene registros de inventario asociados");
        }

        if (movimientoRepository
                .existsByBodegaOrigenIdOrBodegaDestinoId(id, id)) {

            throw new BadRequestException(
                    "La bodega tiene movimientos registrados");
        }

        String valoresAnteriores = jsonUtil.convertir(
                bodegaMapper.toResponse(bodega)
        );

        bodegaRepository.delete(bodega);

        auditoriaService.registrar(
                TipoOperacionAuditoria.DELETE,
                usuario,
                "Bodega",
                id,
                valoresAnteriores,
                null
        );
    }

    // Valida que el encargado pertenezca a la bodega.
    private Usuario validarEncargado(Long encargadoId, Long bodegaId) {

        if (encargadoId == null) {
            return null;
        }

        Usuario encargado = usuarioRepository.findById(encargadoId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Encargado no encontrado"));

        if (encargado.getRol() != Rol.EMPLEADO
                || encargado.getEstado() != EstadoUsuario.ACTIVO) {

            throw new BadRequestException(
                    "El encargado debe ser un empleado activo");
        }

        UsuarioBodega asignacion = usuarioBodegaRepository
                .findByUsuarioId(encargadoId)
                .orElseThrow(() -> new BadRequestException(
                        "El encargado no tiene una bodega asignada"));

        if (!asignacion.getBodega().getId().equals(bodegaId)) {

            throw new BadRequestException(
                    "El encargado debe pertenecer a esta bodega");
        }

        return encargado;
    }
}