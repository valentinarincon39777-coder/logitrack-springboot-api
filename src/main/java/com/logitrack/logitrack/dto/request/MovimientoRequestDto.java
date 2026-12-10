
package com.logitrack.logitrack.dto.request;

import com.logitrack.logitrack.model.enums.TipoMovimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

@Schema(description = "Datos para registrar una entrada, salida o transferencia")
public record MovimientoRequestDto(

        @Schema(description = "Tipo de movimiento",
                example = "TRANSFERENCIA")
        @NotNull(message = "El tipo de movimiento es obligatorio")
        TipoMovimiento tipo,

        @Schema(description = "ID de la bodega destino, requerido solo para transferencias")
        @Positive(message = "El ID de la bodega destino debe ser positivo")
        Long bodegaDestinoId,

        @Schema(description = "Observacion opcional del movimiento",
                example = "Traslado de mercancia a otra sede")
        @Size(max = 500, message = "La observacion no puede superar los 500 caracteres")
        String observacion,

        @Schema(description = "Lista de productos y cantidades del movimiento")
        @NotEmpty(message = "Debe incluir al menos un producto")
        List<@NotNull @Valid DetalleMovimientoRequestDto> detalles

) {}
