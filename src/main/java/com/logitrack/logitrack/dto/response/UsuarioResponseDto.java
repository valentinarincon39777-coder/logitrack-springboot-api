
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Informacion de un usuario del sistema")
public record UsuarioResponseDto(

        @Schema(description = "Identificador del usuario", example = "5")
        Long id,

        @Schema(description = "Nombre del usuario", example = "Carlos")
        String nombre,

        @Schema(description = "Apellido del usuario", example = "Gomez")
        String apellido,

        @Schema(description = "Direccion del usuario", example = "Calle 15 #20-30")
        String direccion,

        @Schema(description = "Correo electronico", example = "carlos@empresa.com")
        String correo,

        @Schema(description = "Rol del usuario", example = "EMPLEADO")
        String rol,

        @Schema(description = "Estado actual", example = "ACTIVO")
        String estado,

        @Schema(description = "Fecha de registro")
        LocalDateTime fechaRegistro,

        @Schema(description = "ID de la bodega asignada, si existe")
        Long bodegaId,

        @Schema(description = "Nombre de la bodega asignada")
        String nombreBodega

) {}
