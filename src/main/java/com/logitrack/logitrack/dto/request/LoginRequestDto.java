
package com.logitrack.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciales para iniciar sesion")
public record LoginRequestDto(

        @Schema(description = "Correo electronico", example = "carlos@empresa.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo debe tener un formato valido")
        String correo,

        @Schema(description = "Contrasena del usuario",
                accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "La contrasena es obligatoria")
        String contrasena

) {}
