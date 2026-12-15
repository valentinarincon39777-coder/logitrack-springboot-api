package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.request.DepartamentoRequestDto;
import com.logitrack.logitrack.dto.response.DepartamentoResponseDto;
import com.logitrack.logitrack.service.DepartamentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/departamentos")
@RequiredArgsConstructor
@Tag(name = "Departamentos", description = "Gestion de departamentos")
public class DepartamentoController {

    private final DepartamentoService departamentoService;

    // Registra un departamento.
    @PostMapping
    @Operation(summary = "Crear departamento")
    public ResponseEntity<DepartamentoResponseDto> guardar(
            @Valid @RequestBody DepartamentoRequestDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(departamentoService.guardar(dto));
    }

    // Lista todos los departamentos.
    @GetMapping
    @Operation(summary = "Listar departamentos")
    public ResponseEntity<List<DepartamentoResponseDto>> listar() {

        return ResponseEntity.ok(departamentoService.listar());
    }

    // Consulta un departamento por su ID.
    @GetMapping("/{id}")
    @Operation(summary = "Buscar departamento por ID")
    public ResponseEntity<DepartamentoResponseDto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(departamentoService.buscarPorId(id));
    }

    // Actualiza los datos de un departamento.
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar departamento")
    public ResponseEntity<DepartamentoResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody DepartamentoRequestDto dto) {

        return ResponseEntity.ok(departamentoService.actualizar(id, dto));
    }

    // Elimina un departamento sin ciudades asociadas.
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar departamento",
            description = "Solo permite eliminar departamentos sin ciudades asociadas"
    )
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        departamentoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}