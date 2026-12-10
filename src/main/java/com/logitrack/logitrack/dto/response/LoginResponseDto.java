
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Respuesta de autenticacion exitosa")
public record LoginResponseDto(

        @Schema(description = "Token JWT generado")
        String token,

        @Schema(description = "ID del usuario autenticado", example = "5")
        Long usuarioId,

        @Schema(description = "Nombre del usuario", example = "Carlos")
        String nombre,

        @Schema(description = "Rol del usuario", example = "EMPLEADO")
        String rol,

        @Schema(description = "ID de la bodega asignada; nulo para administradores",
                example = "2", nullable = true)
        Long bodegaId

) {}
