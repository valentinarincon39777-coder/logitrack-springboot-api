package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.response.InventarioResponseDto;
import com.logitrack.logitrack.dto.response.StockTotalProductoResponseDto;
import com.logitrack.logitrack.mapper.InventarioMapper;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.UsuarioBodega;
import com.logitrack.logitrack.model.enums.Rol;
import com.logitrack.logitrack.repository.BodegaRepository;
import com.logitrack.logitrack.repository.InventarioRepository;
import com.logitrack.logitrack.repository.ProductoRepository;
import com.logitrack.logitrack.repository.UsuarioBodegaRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.InventarioService;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventarioServiceImpl implements InventarioService {

    private final InventarioRepository inventarioRepository;
    private final UsuarioBodegaRepository usuarioBodegaRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final InventarioMapper inventarioMapper;
    private final UsuarioAutenticado usuarioAutenticado;

    // Consulta las existencias disponibles para el usuario.
    @Override
    public List<InventarioResponseDto> listar() {

        Usuario usuario = usuarioAutenticado.obtener();

        if (usuario.getRol() == Rol.ADMIN) {

            return inventarioRepository.findAll().stream()
                    .map(inventarioMapper::toResponse)
                    .toList();
        }

        Long bodegaId = obtenerBodegaEmpleado(usuario);

        return inventarioRepository.findByBodegaId(bodegaId)
                .stream()
                .map(inventarioMapper::toResponse)
                .toList();
    }

    // Consulta las existencias de una bodega.
    @Override
    public List<InventarioResponseDto> listarPorBodega(Long bodegaId) {

        Usuario usuario = usuarioAutenticado.obtener();

        if (usuario.getRol() == Rol.EMPLEADO
                && !obtenerBodegaEmpleado(usuario).equals(bodegaId)) {

            throw new AccessDeniedException(
                    "No tienes acceso al inventario de esta bodega");
        }

        if (!bodegaRepository.existsById(bodegaId)) {

            throw new EntityNotFoundException(
                    "Bodega no encontrada");
        }

        return inventarioRepository.findByBodegaId(bodegaId)
                .stream()
                .map(inventarioMapper::toResponse)
                .toList();
    }

    // Consulta las existencias de un producto.
    @Override
    public List<InventarioResponseDto> listarPorProducto(Long productoId) {

        Usuario usuario = usuarioAutenticado.obtener();

        if (!productoRepository.existsById(productoId)) {
            throw new EntityNotFoundException(
                    "Producto no encontrado");
        }

        if (usuario.getRol() == Rol.ADMIN) {

            return inventarioRepository.findByProductoId(productoId)
                    .stream()
                    .map(inventarioMapper::toResponse)
                    .toList();
        }

        Long bodegaId = obtenerBodegaEmpleado(usuario);

        return inventarioRepository
                .findByProductoIdAndBodegaId(productoId, bodegaId)
                .stream()
                .map(inventarioMapper::toResponse)
                .toList();
    }

    // Consulta los productos con menos de diez unidades.
    @Override
    public List<InventarioResponseDto> listarStockBajo() {

        Usuario usuario = usuarioAutenticado.obtener();

        if (usuario.getRol() == Rol.ADMIN) {

            return inventarioRepository.findByCantidadLessThan(10)
                    .stream()
                    .map(inventarioMapper::toResponse)
                    .toList();
        }

        Long bodegaId = obtenerBodegaEmpleado(usuario);

        return inventarioRepository
                .findByBodegaIdAndCantidadLessThan(bodegaId, 10)
                .stream()
                .map(inventarioMapper::toResponse)
                .toList();
    }

    // Consulta el stock total de cada producto en la empresa.
    @Override
    public List<StockTotalProductoResponseDto> stockTotalPorProducto() {

        usuarioAutenticado.obtenerAdmin();

        return inventarioRepository.stockTotalPorProducto();
    }

    // Obtiene la bodega asignada al empleado.
    private Long obtenerBodegaEmpleado(Usuario usuario) {

        UsuarioBodega asignacion = usuarioBodegaRepository
                .findByUsuarioId(usuario.getId())
                .orElseThrow(() -> new AccessDeniedException(
                        "El empleado no tiene una bodega asignada"));

        return asignacion.getBodega().getId();
    }
}