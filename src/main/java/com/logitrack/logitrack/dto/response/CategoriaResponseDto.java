
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de una categoria")
public record CategoriaResponseDto(

        @Schema(description = "Identificador de la categoria", example = "1")
        Long id,

        @Schema(description = "Nombre de la categoria", example = "Alimentos")
        String nombre,

        @Schema(description = "Descripcion de la categoria", example = "Productos alimenticios")
        String descripcion

) {}
