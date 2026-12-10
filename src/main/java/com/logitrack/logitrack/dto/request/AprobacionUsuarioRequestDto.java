
package com.logitrack.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Datos para aprobar la solicitud de registro de un empleado")
public record AprobacionUsuarioRequestDto(

        @Schema(description = "ID de la bodega que se asignara al empleado", example = "2")
        @NotNull(message = "La bodega es obligatoria")
        @Positive(message = "El ID de la bodega debe ser positivo")
        Long bodegaId

) {}
