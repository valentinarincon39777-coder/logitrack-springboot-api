
package com.logitrack.logitrack.mapper;

import com.logitrack.logitrack.dto.response.DetalleMovimientoResponseDto;
import com.logitrack.logitrack.dto.response.MovimientoResponseDto;
import com.logitrack.logitrack.model.Bodega;
import com.logitrack.logitrack.model.DetalleMovimiento;
import com.logitrack.logitrack.model.Movimiento;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class MovimientoMapper {

    public DetalleMovimientoResponseDto toDetalleResponse(
            DetalleMovimiento detalle) {

        return new DetalleMovimientoResponseDto(
                detalle.getId(),
                detalle.getProducto().getId(),
                detalle.getProducto().getNombre(),
                detalle.getCantidad()
        );
    }

    public MovimientoResponseDto toResponse(
            Movimiento movimiento,
            List<DetalleMovimiento> detalles) {

        List<DetalleMovimientoResponseDto> detallesDto = new ArrayList<>();

        for (DetalleMovimiento detalle : detalles) {
            detallesDto.add(toDetalleResponse(detalle));
        }

        Bodega origen = movimiento.getBodegaOrigen();
        Bodega destino = movimiento.getBodegaDestino();

        return new MovimientoResponseDto(
                movimiento.getId(),
                movimiento.getTipo().name(),
                movimiento.getFecha(),
                movimiento.getUsuario().getId(),
                movimiento.getUsuario().getNombre() + " "
                        + movimiento.getUsuario().getApellido(),
                origen != null ? origen.getId() : null,
                origen != null ? origen.getNombre() : null,
                destino != null ? destino.getId() : null,
                destino != null ? destino.getNombre() : null,
                movimiento.getObservacion(),
                detallesDto
        );
    }
}
