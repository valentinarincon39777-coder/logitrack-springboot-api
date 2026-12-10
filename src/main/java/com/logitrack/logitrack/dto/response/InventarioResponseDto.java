
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Existencias de un producto en una bodega")
public record InventarioResponseDto(

        @Schema(description = "Identificador del inventario", example = "1")
        Long id,

        @Schema(description = "ID del producto", example = "1")
        Long productoId,

        @Schema(description = "Nombre del producto", example = "Arroz 1 kg")
        String nombreProducto,

        @Schema(description = "ID de la bodega", example = "2")
        Long bodegaId,

        @Schema(description = "Nombre de la bodega", example = "Bodega Central")
        String nombreBodega,

        @Schema(description = "Cantidad disponible", example = "100")
        Integer cantidad,

        @Schema(description = "Fecha de la ultima actualizacion")
        LocalDateTime fechaActualizacion

) {}

