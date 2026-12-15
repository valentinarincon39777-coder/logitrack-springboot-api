package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record BodegaDestinoResponseDto(

        @Schema(description = "ID de la bodega", example = "2")
        Long id,

        @Schema(description = "Nombre de la bodega", example = "Bodega Medellin")
        String nombre

) {
}