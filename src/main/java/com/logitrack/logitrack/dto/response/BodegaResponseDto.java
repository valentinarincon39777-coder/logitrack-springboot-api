
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Informacion de una bodega")
public record BodegaResponseDto(

        @Schema(description = "Identificador de la bodega", example = "1")
        Long id,

        @Schema(description = "Nombre de la bodega", example = "Bodega Central")
        String nombre,

        @Schema(description = "Direccion de la bodega", example = "Calle 80 #15-20")
        String direccion,

        @Schema(description = "Capacidad maxima en unidades", example = "1000")
        Integer capacidad,

        @Schema(description = "ID de la ciudad", example = "1")
        Long ciudadId,

        @Schema(description = "Nombre de la ciudad", example = "Medellín")
        String nombreCiudad,

        @Schema(description = "Nombre del departamento", example = "Antioquia")
        String nombreDepartamento,

        @Schema(description = "ID del encargado, si existe", example = "3")
        Long encargadoId,

        @Schema(description = "Nombre completo del encargado", example = "Juan Pérez")
        String nombreEncargado

) {}
