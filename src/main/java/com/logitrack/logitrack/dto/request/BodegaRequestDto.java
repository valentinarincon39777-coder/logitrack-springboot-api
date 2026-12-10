
package com.logitrack.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar o actualizar una bodega")
public record BodegaRequestDto(

        @Schema(description = "Nombre de la bodega", example = "Bodega Central")
        @NotBlank(message = "El nombre de la bodega es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
        String nombre,

        @Schema(description = "Direccion de la bodega", example = "Calle 80 #15-20")
        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 200, message = "La direccion no puede superar los 200 caracteres")
        String direccion,

        @Schema(description = "Capacidad maxima de almacenamiento en unidades", example = "1000")
        @NotNull(message = "La capacidad es obligatoria")
        @Positive(message = "La capacidad debe ser mayor que cero")
        Integer capacidad,

        @Schema(description = "ID de la ciudad donde se encuentra la bodega", example = "1")
        @NotNull(message = "La ciudad es obligatoria")
        @Positive(message = "El ID de la ciudad debe ser positivo")
        Long ciudadId,

        @Schema(description = "ID del empleado encargado de la bodega", example = "3",
                nullable = true)
        @Positive(message = "El ID del encargado debe ser positivo")
        Long encargadoId

) {}
