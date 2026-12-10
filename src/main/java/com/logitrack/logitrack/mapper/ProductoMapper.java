
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.request.ProductoRequestDto;
import com.logitrack.logitrack.dto.response.ProductoResponseDto;
import com.logitrack.logitrack.model.Categoria;
import com.logitrack.logitrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public Producto toEntity(ProductoRequestDto dto,
                             Categoria categoria) {
        Producto producto = new Producto();
        producto.setCodigo(dto.codigo());
        producto.setNombre(dto.nombre());
        producto.setDescripcion(dto.descripcion());
        producto.setPrecio(dto.precio());
        producto.setCategoria(categoria);
        return producto;
    }

    public ProductoResponseDto toResponse(Producto producto) {
        return new ProductoResponseDto(
                producto.getId(),
                producto.getCodigo(),
                producto.getNombre(),
                producto.getDescripcion(),
                producto.getPrecio(),
                producto.getCategoria().getId(),
                producto.getCategoria().getNombre()
        );
    }

    public void actualizarEntidad(Producto producto,
                                  ProductoRequestDto dto,
                                  Categoria categoria) {
        producto.setCodigo(dto.codigo());
        producto.setNombre(dto.nombre());
        producto.setDescripcion(dto.descripcion());
        producto.setPrecio(dto.precio());
        producto.setCategoria(categoria);
    }
}
