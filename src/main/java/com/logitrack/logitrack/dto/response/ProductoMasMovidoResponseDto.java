
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Producto con mayor cantidad de unidades movilizadas")
public record ProductoMasMovidoResponseDto(

        @Schema(description = "ID del producto", example = "3")
        Long productoId,

        @Schema(description = "Codigo del producto", example = "PROD-003")
        String codigo,

        @Schema(description = "Nombre del producto", example = "Arroz 1 kg")
        String nombre,

        @Schema(description = "Cantidad total de unidades movilizadas", example = "450")
        Long cantidadMovilizada

) {}

