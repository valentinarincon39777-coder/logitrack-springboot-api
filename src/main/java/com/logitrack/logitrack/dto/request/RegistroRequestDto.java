
package com.logitrack.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos para solicitar el registro de un empleado")
public record RegistroRequestDto(

        @Schema(description = "Nombre del empleado", example = "Carlos")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombre,

        @Schema(description = "Apellido del empleado", example = "Gomez")
        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 100, message = "El apellido no puede superar los 100 caracteres")
        String apellido,

        @Schema(description = "Direccion del empleado", example = "Calle 15 #20-30")
        @NotBlank(message = "La direccion es obligatoria")
        @Size(max = 200, message = "La direccion no puede superar los 200 caracteres")
        String direccion,

        @Schema(description = "Correo electronico", example = "carlos@empresa.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo debe tener un formato valido")
        @Size(max = 150, message = "El correo no puede superar los 150 caracteres")
        String correo,

        @Schema(description = "Contrasena del empleado",
                example = "ClaveSegura123!",
                accessMode = Schema.AccessMode.WRITE_ONLY)
        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, max = 72,
                message = "La contrasena debe tener entre 8 y 72 caracteres")
        String contrasena

) {}
