
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de una ciudad")
public record CiudadResponseDto(

        @Schema(description = "Identificador de la ciudad", example = "1")
        Long id,

        @Schema(description = "Nombre de la ciudad", example = "Medellín")
        String nombre,

        @Schema(description = "ID del departamento", example = "1")
        Long departamentoId,

        @Schema(description = "Nombre del departamento", example = "Antioquia")
        String nombreDepartamento

) {}
