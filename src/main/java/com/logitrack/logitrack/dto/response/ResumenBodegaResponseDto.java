
package com.logitrack.logitrack.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resumen general del inventario de una bodega")
public record ResumenBodegaResponseDto(

        @Schema(description = "ID de la bodega", example = "2")
        Long bodegaId,

        @Schema(description = "Nombre de la bodega", example = "Bodega Central")
        String nombreBodega,

        @Schema(description = "Ciudad donde se encuentra la bodega", example = "Medellín")
        String ciudad,

        @Schema(description = "Capacidad maxima en unidades", example = "1000")
        Integer capacidad,

        @Schema(description = "Cantidad total de unidades almacenadas", example = "650")
        Long unidadesAlmacenadas,

        @Schema(description = "Cantidad de unidades disponibles para almacenar", example = "350")
        Long capacidadDisponible,

        @Schema(description = "Numero de productos diferentes almacenados", example = "25")
        Long productosDiferentes

) {}
