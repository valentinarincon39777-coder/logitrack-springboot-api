package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.request.CategoriaRequestDto;
import com.logitrack.logitrack.dto.response.CategoriaResponseDto;
import com.logitrack.logitrack.exception.BadRequestException;
import com.logitrack.logitrack.mapper.CategoriaMapper;
import com.logitrack.logitrack.model.Categoria;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.repository.CategoriaRepository;
import com.logitrack.logitrack.repository.ProductoRepository;
import com.logitrack.logitrack.security.UsuarioAutenticado;
import com.logitrack.logitrack.service.AuditoriaService;
import com.logitrack.logitrack.service.CategoriaService;
import com.logitrack.logitrack.util.JsonUtil;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CategoriaServiceImpl implements CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final CategoriaMapper categoriaMapper;
    private final ProductoRepository productoRepository;
    private final AuditoriaService auditoriaService;
    private final UsuarioAutenticado usuarioAutenticado;
    private final JsonUtil jsonUtil;

    // Registra una nueva categoria.
    @Override
    public CategoriaResponseDto guardar(CategoriaRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        if (categoriaRepository.existsByNombre(dto.nombre())) {
            throw new BadRequestException("La categoria ya existe");
        }

        Categoria categoria = categoriaMapper.toEntity(dto);

        Categoria categoriaGuardada =
                categoriaRepository.save(categoria);

        CategoriaResponseDto respuesta =
                categoriaMapper.toResponse(categoriaGuardada);

        auditoriaService.registrar(
                TipoOperacionAuditoria.INSERT,
                usuario,
                "Categoria",
                categoriaGuardada.getId(),
                null,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Consulta todas las categorias.
    @Override
    public List<CategoriaResponseDto> listar() {

        usuarioAutenticado.obtener();

        return categoriaRepository.findAll().stream()
                .map(categoriaMapper::toResponse)
                .toList();
    }

    // Busca una categoria por su ID.
    @Override
    public CategoriaResponseDto buscarPorId(Long id) {

        usuarioAutenticado.obtener();

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Categoria no encontrada"));

        return categoriaMapper.toResponse(categoria);
    }

    // Actualiza los datos de una categoria.
    @Override
    public CategoriaResponseDto actualizar(
            Long id, CategoriaRequestDto dto) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Categoria no encontrada"));

        if (categoriaRepository.existsByNombreAndIdNot(dto.nombre(), id)) {
            throw new BadRequestException("El nombre de la categoria ya existe");
        }

        String valoresAnteriores = jsonUtil.convertir(
                categoriaMapper.toResponse(categoria)
        );

        categoriaMapper.actualizarEntidad(categoria, dto);

        Categoria categoriaActualizada =
                categoriaRepository.save(categoria);

        CategoriaResponseDto respuesta =
                categoriaMapper.toResponse(categoriaActualizada);

        auditoriaService.registrar(
                TipoOperacionAuditoria.UPDATE,
                usuario,
                "Categoria",
                id,
                valoresAnteriores,
                jsonUtil.convertir(respuesta)
        );

        return respuesta;
    }

    // Elimina una categoria sin productos asociados.
    @Override
    public void eliminar(Long id) {

        Usuario usuario = usuarioAutenticado.obtenerAdmin();

        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Categoria no encontrada"));

        if (productoRepository.existsByCategoriaId(id)) {
            throw new BadRequestException(
                    "No se puede eliminar una categoria con productos asociados");
        }

        String valoresAnteriores = jsonUtil.convertir(
                categoriaMapper.toResponse(categoria)
        );

        categoriaRepository.delete(categoria);

        auditoriaService.registrar(
                TipoOperacionAuditoria.DELETE,
                usuario,
                "Categoria",
                id,
                valoresAnteriores,
                null
        );
    }
}