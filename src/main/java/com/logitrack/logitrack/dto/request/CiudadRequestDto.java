
package com.logitrack.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar o actualizar una ciudad")
public record CiudadRequestDto(

        @Schema(description = "Nombre de la ciudad", example = "Medellín")
        @NotBlank(message = "El nombre de la ciudad es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @Schema(description = "ID del departamento al que pertenece", example = "1")
        @NotNull(message = "El departamento es obligatorio")
        @Positive(message = "El ID del departamento debe ser positivo")
        Long departamentoId

) {}
