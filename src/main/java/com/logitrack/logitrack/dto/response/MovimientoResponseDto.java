
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Informacion completa de un movimiento de inventario")
public record MovimientoResponseDto(

        @Schema(description = "ID del movimiento", example = "15")
        Long id,

        @Schema(description = "Tipo de movimiento", example = "TRANSFERENCIA")
        String tipo,

        @Schema(description = "Fecha y hora del movimiento")
        LocalDateTime fecha,

        @Schema(description = "ID del empleado responsable", example = "5")
        Long usuarioId,

        @Schema(description = "Nombre del empleado responsable", example = "Carlos Gomez")
        String nombreUsuario,

        @Schema(description = "ID de la bodega de origen")
        Long bodegaOrigenId,

        @Schema(description = "Nombre de la bodega de origen")
        String nombreBodegaOrigen,

        @Schema(description = "ID de la bodega de destino")
        Long bodegaDestinoId,

        @Schema(description = "Nombre de la bodega de destino")
        String nombreBodegaDestino,

        @Schema(description = "Observacion del movimiento")
        String observacion,

        @Schema(description = "Productos y cantidades del movimiento")
        List<DetalleMovimientoResponseDto> detalles

) {}
