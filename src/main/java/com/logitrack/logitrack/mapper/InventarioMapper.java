
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.response.InventarioResponseDto;
import com.logitrack.logitrack.model.Inventario;
import org.springframework.stereotype.Component;

@Component
public class InventarioMapper {

    public InventarioResponseDto toResponse(Inventario inventario) {
        return new InventarioResponseDto(
                inventario.getId(),
                inventario.getProducto().getId(),
                inventario.getProducto().getNombre(),
                inventario.getBodega().getId(),
                inventario.getBodega().getNombre(),
                inventario.getCantidad(),
                inventario.getFechaActualizacion()
        );
    }
}
