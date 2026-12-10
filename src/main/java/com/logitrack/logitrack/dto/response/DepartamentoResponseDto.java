
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de un departamento")
public record DepartamentoResponseDto(

        @Schema(description = "Identificador del departamento", example = "1")
        Long id,

        @Schema(description = "Nombre del departamento", example = "Antioquia")
        String nombre

) {}
