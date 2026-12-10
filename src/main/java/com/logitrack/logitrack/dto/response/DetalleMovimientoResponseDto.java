
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Detalle de un producto incluido en un movimiento")
public record DetalleMovimientoResponseDto(

        @Schema(description = "ID del detalle", example = "1")
        Long id,

        @Schema(description = "ID del producto", example = "3")
        Long productoId,

        @Schema(description = "Nombre del producto", example = "Arroz 1 kg")
        String nombreProducto,

        @Schema(description = "Cantidad movilizada", example = "10")
        Integer cantidad

) {}
