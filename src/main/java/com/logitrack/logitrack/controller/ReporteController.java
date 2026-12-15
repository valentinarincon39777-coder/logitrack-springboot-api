package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.response.ProductoMasMovidoResponseDto;
import com.logitrack.logitrack.dto.response.ResumenBodegaResponseDto;
import com.logitrack.logitrack.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
@Tag(name = "Reportes", description = "Consulta de reportes generales de LogiTrack")
public class ReporteController {

    private final ReporteService reporteService;

    // Consulta el resumen de todas las bodegas.
    @GetMapping("/bodegas")
    @Operation(
            summary = "Consultar resumen de bodegas",
            description = "Muestra las existencias, capacidad disponible y cantidad de productos diferentes de cada bodega"
    )
    public ResponseEntity<List<ResumenBodegaResponseDto>> resumenBodegas() {

        return ResponseEntity.ok(
                reporteService.resumenBodegas());
    }

    // Consulta el resumen de una bodega.
    @GetMapping("/bodegas/{bodegaId}")
    @Operation(summary = "Consultar resumen por bodega")
    public ResponseEntity<ResumenBodegaResponseDto> resumenPorBodega(
            @PathVariable Long bodegaId) {

        return ResponseEntity.ok(
                reporteService.resumenPorBodega(bodegaId));
    }

    // Consulta los productos con mayor cantidad movilizada.
    @GetMapping("/productos-mas-movidos")
    @Operation(
            summary = "Consultar productos mas movidos",
            description = "Lista los productos ordenados de mayor a menor cantidad movilizada"
    )
    public ResponseEntity<List<ProductoMasMovidoResponseDto>> productosMasMovidos() {

        return ResponseEntity.ok(
                reporteService.productosMasMovidos());
    }
}