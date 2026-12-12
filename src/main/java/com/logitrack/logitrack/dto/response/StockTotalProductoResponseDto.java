package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Stock total de un producto en todas las bodegas")
public record StockTotalProductoResponseDto(

        @Schema(description = "ID del producto", example = "1")
        Long productoId,

        @Schema(description = "Codigo del producto", example = "PROD-001")
        String codigo,

        @Schema(description = "Nombre del producto", example = "Arroz 1 kg")
        String nombre,

        @Schema(description = "Cantidad total disponible", example = "150")
        Long cantidadTotal

) {}
