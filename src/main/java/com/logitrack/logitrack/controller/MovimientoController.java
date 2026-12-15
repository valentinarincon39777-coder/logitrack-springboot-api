package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.request.MovimientoRequestDto;
import com.logitrack.logitrack.dto.response.MovimientoResponseDto;
import com.logitrack.logitrack.service.MovimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
@Tag(name = "Movimientos", description = "Registro y consulta de movimientos de inventario")
public class MovimientoController {

    private final MovimientoService movimientoService;

    // Registra una entrada, salida o transferencia.
    @PostMapping
    @Operation(
            summary = "Registrar movimiento",
            description = "Permite al empleado registrar movimientos desde su bodega asignada"
    )
    public ResponseEntity<MovimientoResponseDto> registrar(
            @Valid @RequestBody MovimientoRequestDto dto,
            Principal principal) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movimientoService.registrar(dto, principal.getName()));
    }

    // Lista los movimientos disponibles para el usuario autenticado.
    @GetMapping
    @Operation(
            summary = "Listar movimientos",
            description = "El administrador consulta todos los movimientos y el empleado los asociados a su bodega"
    )
    public ResponseEntity<List<MovimientoResponseDto>> listar() {

        return ResponseEntity.ok(movimientoService.listar());
    }

    // Consulta un movimiento por su ID.
    @GetMapping("/{id}")
    @Operation(summary = "Buscar movimiento por ID")
    public ResponseEntity<MovimientoResponseDto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(movimientoService.buscarPorId(id));
    }

    // Lista los movimientos asociados a una bodega.
    @GetMapping("/bodega/{bodegaId}")
    @Operation(summary = "Listar movimientos por bodega")
    public ResponseEntity<List<MovimientoResponseDto>> listarPorBodega(
            @PathVariable Long bodegaId) {

        return ResponseEntity.ok(
                movimientoService.listarPorBodega(bodegaId));
    }

    // Lista los movimientos dentro de un rango de fechas.
    @GetMapping("/fechas")
    @Operation(summary = "Listar movimientos por rango de fechas")
    public ResponseEntity<List<MovimientoResponseDto>> listarPorFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fin) {

        return ResponseEntity.ok(
                movimientoService.listarPorFechas(inicio, fin));
    }
}