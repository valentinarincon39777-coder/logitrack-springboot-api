package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.request.CiudadRequestDto;
import com.logitrack.logitrack.dto.response.CiudadResponseDto;
import com.logitrack.logitrack.service.CiudadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ciudades")
@RequiredArgsConstructor
@Tag(name = "Ciudades", description = "Gestion de ciudades")
public class CiudadController {

    private final CiudadService ciudadService;

    // Registra una ciudad asociada a un departamento.
    @PostMapping
    @Operation(summary = "Crear ciudad")
    public ResponseEntity<CiudadResponseDto> guardar(
            @Valid @RequestBody CiudadRequestDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ciudadService.guardar(dto));
    }

    // Lista todas las ciudades.
    @GetMapping
    @Operation(summary = "Listar ciudades")
    public ResponseEntity<List<CiudadResponseDto>> listar() {

        return ResponseEntity.ok(ciudadService.listar());
    }

    // Consulta una ciudad por su ID.
    @GetMapping("/{id}")
    @Operation(summary = "Buscar ciudad por ID")
    public ResponseEntity<CiudadResponseDto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(ciudadService.buscarPorId(id));
    }

    // Lista las ciudades de un departamento.
    @GetMapping("/departamento/{departamentoId}")
    @Operation(summary = "Listar ciudades por departamento")
    public ResponseEntity<List<CiudadResponseDto>> listarPorDepartamento(
            @PathVariable Long departamentoId) {

        return ResponseEntity.ok(
                ciudadService.listarPorDepartamento(departamentoId));
    }

    // Actualiza los datos de una ciudad.
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar ciudad")
    public ResponseEntity<CiudadResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CiudadRequestDto dto) {

        return ResponseEntity.ok(ciudadService.actualizar(id, dto));
    }

    // Elimina una ciudad sin bodegas asociadas.
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar ciudad",
            description = "Solo permite eliminar ciudades sin bodegas asociadas"
    )
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        ciudadService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}