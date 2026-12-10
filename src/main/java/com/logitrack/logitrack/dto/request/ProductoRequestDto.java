
package com.logitrack.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

@Schema(description = "Datos para registrar o actualizar un producto")
public record ProductoRequestDto(

        @Schema(description = "Codigo unico del producto", example = "PROD-001")
        @NotBlank(message = "El codigo del producto es obligatorio")
        @Size(max = 50, message = "El codigo no puede superar los 50 caracteres")
        String codigo,

        @Schema(description = "Nombre del producto", example = "Arroz 1 kg")
        @NotBlank(message = "El nombre del producto es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar los 150 caracteres")
        String nombre,

        @Schema(description = "Descripcion opcional", example = "Arroz blanco empacado")
        @Size(max = 255, message = "La descripcion no puede superar los 255 caracteres")
        String descripcion,

        @Schema(description = "Precio del producto", example = "3.50")
        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.0", message = "El precio no puede ser negativo")
        @Digits(integer = 10, fraction = 2,
                message = "El precio admite hasta 10 enteros y 2 decimales")
        BigDecimal precio,

        @Schema(description = "ID de la categoria del producto", example = "1")
        @NotNull(message = "La categoria es obligatoria")
        @Positive(message = "El ID de la categoria debe ser positivo")
        Long categoriaId

) {}
