package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.request.BodegaRequestDto;
import com.logitrack.logitrack.dto.response.BodegaResponseDto;
import com.logitrack.logitrack.service.BodegaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import com.logitrack.logitrack.dto.response.BodegaDestinoResponseDto;

import java.util.List;

@RestController
@RequestMapping("/bodegas")
@RequiredArgsConstructor
@Tag(name = "Bodegas", description = "Gestion de bodegas de LogiTrack")
public class BodegaController {

    private final BodegaService bodegaService;

    // Registra una bodega sin encargado inicial.
    @PostMapping
    @Operation(
            summary = "Crear bodega",
            description = "Registra una bodega sin encargado asignado"
    )
    public ResponseEntity<BodegaResponseDto> guardar(
            @Valid @RequestBody BodegaRequestDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bodegaService.guardar(dto));
    }

    // Lista las bodegas disponibles para el usuario autenticado.
    @GetMapping
    @Operation(
            summary = "Listar bodegas",
            description = "El administrador consulta todas las bodegas y el empleado solo su bodega asignada"
    )
    public ResponseEntity<List<BodegaResponseDto>> listar() {

        return ResponseEntity.ok(bodegaService.listar());
    }

    // Consulta una bodega por su ID.
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar bodega por ID",
            description = "El empleado solo puede consultar su bodega asignada"
    )
    public ResponseEntity<BodegaResponseDto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(bodegaService.buscarPorId(id));
    }

    // Lista las bodegas ubicadas en una ciudad.
    @GetMapping("/ciudad/{ciudadId}")
    @Operation(
            summary = "Listar bodegas por ciudad",
            description = "Disponible exclusivamente para administradores"
    )
    public ResponseEntity<List<BodegaResponseDto>> listarPorCiudad(
            @PathVariable Long ciudadId) {

        return ResponseEntity.ok(
                bodegaService.listarPorCiudad(ciudadId));
    }

    // Actualiza los datos, capacidad y encargado de una bodega.
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar bodega",
            description = "Permite modificar los datos de la bodega respetando su capacidad ocupada y las reglas de asignacion del encargado"
    )
    public ResponseEntity<BodegaResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody BodegaRequestDto dto) {

        return ResponseEntity.ok(bodegaService.actualizar(id, dto));
    }

    // Elimina una bodega sin referencias asociadas.
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar bodega",
            description = "Solo permite eliminar bodegas sin referencias en asignaciones, inventario o movimientos"
    )
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        bodegaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }


    // Lista las bodegas disponibles como destino de transferencia.
    @GetMapping("/destinos")
    @Operation(
            summary = "Listar bodegas de destino",
            description = "Permite al empleado consultar los destinos disponibles para realizar transferencias"
    )
    public ResponseEntity<List<BodegaDestinoResponseDto>> listarDestinos() {

        return ResponseEntity.ok(bodegaService.listarDestinos());
    }
}