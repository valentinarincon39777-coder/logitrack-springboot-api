
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Informacion general de un producto")
public record ProductoResponseDto(

        @Schema(description = "Identificador del producto", example = "1")
        Long id,

        @Schema(description = "Codigo del producto", example = "PROD-001")
        String codigo,

        @Schema(description = "Nombre del producto", example = "Arroz 1 kg")
        String nombre,

        @Schema(description = "Descripcion del producto", example = "Arroz blanco empacado")
        String descripcion,

        @Schema(description = "Precio del producto", example = "3.50")
        BigDecimal precio,

        @Schema(description = "ID de la categoria", example = "1")
        Long categoriaId,

        @Schema(description = "Nombre de la categoria", example = "Alimentos")
        String nombreCategoria

) {}
