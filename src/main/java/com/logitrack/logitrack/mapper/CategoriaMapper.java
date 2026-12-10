
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.request.CategoriaRequestDto;
import com.logitrack.logitrack.dto.response.CategoriaResponseDto;
import com.logitrack.logitrack.model.Categoria;
import org.springframework.stereotype.Component;

@Component
public class CategoriaMapper {

    public Categoria toEntity(CategoriaRequestDto dto) {
        Categoria categoria = new Categoria();
        categoria.setNombre(dto.nombre());
        categoria.setDescripcion(dto.descripcion());
        return categoria;
    }

    public CategoriaResponseDto toResponse(Categoria categoria) {
        return new CategoriaResponseDto(
                categoria.getId(),
                categoria.getNombre(),
                categoria.getDescripcion()
        );
    }

    public void actualizarEntidad(Categoria categoria,
                                  CategoriaRequestDto dto) {
        categoria.setNombre(dto.nombre());
        categoria.setDescripcion(dto.descripcion());
    }
}
