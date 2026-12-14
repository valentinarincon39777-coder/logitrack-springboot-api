package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.request.ProductoRequestDto;
import com.logitrack.logitrack.dto.response.ProductoResponseDto;
import com.logitrack.logitrack.exception.BadRequestException;
import com.logitrack.logitrack.mapper.ProductoMapper;
import com.logitrack.logitrack.model.Categoria;
import com.logitrack.logitrack.model.Producto;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.repository.CategoriaRepository;
import com.logitrack.logitrack.repository.DetalleMovimientoRepository;
import com.logitrack.logitrack.repository.InventarioRepository;
import com.logitrack.logitrack.repository.ProductoRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.AuditoriaService;
import com.logitrack.logitrack.service.ProductoService;
import com.logitrack.logitrack.util.JsonUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final InventarioRepository inventarioRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;
    private final ProductoMapper productoMapper;
    private final AuditoriaService auditoriaService;
    private final UsuarioAutenticado usuarioAutenticado;
    private final JsonUtil jsonUtil;

    // Registra un nuevo producto en el catalogo.
    @Override
    public ProductoResponseDto guardar(ProductoRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        if (productoRepository.existsByCodigo(dto.codigo())) {
            throw new BadRequestException(
                    "El codigo del producto ya existe");
        }

        Categoria categoria = categoriaRepository
                .findById(dto.categoriaId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Categoria no encontrada"));

        Producto producto = productoMapper.toEntity(dto, categoria);

        Producto productoGuardado = productoRepository.save(producto);

        ProductoResponseDto respuesta =
                productoMapper.toResponse(productoGuardado);

        auditoriaService.registrar(
                TipoOperacionAuditoria.INSERT,
                usuario,
                "Producto",
                productoGuardado.getId(),
                null,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Consulta el catalogo de productos.
    @Override
    public List<ProductoResponseDto> listar() {

        usuarioAutenticado.obtener();

        return productoRepository.findAll().stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    // Busca un producto por su ID.
    @Override
    public ProductoResponseDto buscarPorId(Long id) {

        usuarioAutenticado.obtener();

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Producto no encontrado"));

        return productoMapper.toResponse(producto);
    }

    // Consulta los productos de una categoria.
    @Override
    public List<ProductoResponseDto> listarPorCategoria(Long categoriaId) {

        usuarioAutenticado.obtener();

        if (!categoriaRepository.existsById(categoriaId)) {
            throw new EntityNotFoundException(
                    "Categoria no encontrada");
        }

        return productoRepository.findByCategoriaId(categoriaId)
                .stream()
                .map(productoMapper::toResponse)
                .toList();
    }

    // Actualiza los datos de un producto.
    @Override
    public ProductoResponseDto actualizar(
            Long id, ProductoRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Producto no encontrado"));

        if (productoRepository.existsByCodigoAndIdNot(dto.codigo(), id)) {
            throw new BadRequestException(
                    "El codigo del producto ya existe");
        }

        Categoria categoria = categoriaRepository
                .findById(dto.categoriaId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Categoria no encontrada"));

        String valoresAnteriores = jsonUtil.convertir(
                productoMapper.toResponse(producto)
        );

        productoMapper.actualizarEntidad(producto, dto, categoria);

        Producto productoActualizado =
                productoRepository.save(producto);

        ProductoResponseDto respuesta =
                productoMapper.toResponse(productoActualizado);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                usuario,
                "Producto",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Elimina un producto sin inventario ni movimientos asociados.
    @Override
    public void eliminar(Long id) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Producto no encontrado"));

        if (inventarioRepository.existsByProductoId(id)) {
            throw new BadRequestException(
                    "El producto tiene registros de inventario asociados");
        }

        if (detalleMovimientoRepository.existsByProductoId(id)) {
            throw new BadRequestException(
                    "El producto tiene movimientos registrados");
        }

        String valoresAnteriores = jsonUtil.convertir(
                productoMapper.toResponse(producto)
        );

        productoRepository.delete(producto);

        auditoriaService.registrar(
                TipoOperacionAuditoria.DELETE,
                usuario,
                "Producto",
                id,
                valoresAnteriores,
                null
        );
    }
}