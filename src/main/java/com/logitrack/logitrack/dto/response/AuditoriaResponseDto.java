
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Informacion de un registro de auditoria")
public record AuditoriaResponseDto(

        @Schema(description = "ID de la auditoria", example = "1")
        Long id,

        @Schema(description = "Operacion realizada", example = "UPDATE")
        String tipoOperacion,

        @Schema(description = "Fecha y hora de la operacion")
        LocalDateTime fecha,

        @Schema(description = "ID del usuario responsable", example = "5")
        Long usuarioId,

        @Schema(description = "Nombre del usuario responsable", example = "Carlos Gomez")
        String nombreUsuario,

        @Schema(description = "Entidad modificada", example = "Producto")
        String entidadAfectada,

        @Schema(description = "ID del registro modificado", example = "12")
        Long registroAfectadoId,

        @Schema(description = "Informacion anterior en formato JSON",
                example = "{\"precio\":10.00}")
        String valoresAnteriores,

        @Schema(description = "Informacion nueva en formato JSON",
                example = "{\"precio\":12.50}")
        String valoresNuevos

) {}
