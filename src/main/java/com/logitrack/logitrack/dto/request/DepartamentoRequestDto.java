
package com.logitrack.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para registrar o actualizar un departamento")
public record DepartamentoRequestDto(

        @Schema(description = "Nombre del departamento", example = "Antioquia")
        @NotBlank(message = "El nombre del departamento es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre

) {}
