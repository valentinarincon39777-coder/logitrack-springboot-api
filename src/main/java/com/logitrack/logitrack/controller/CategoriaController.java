package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.request.CategoriaRequestDto;
import com.logitrack.logitrack.dto.response.CategoriaResponseDto;
import com.logitrack.logitrack.service.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "Gestion de categorias de productos")
public class CategoriaController {

    private final CategoriaService categoriaService;

    // Registra una categoria.
    @PostMapping
    @Operation(summary = "Crear categoria")
    public ResponseEntity<CategoriaResponseDto> guardar(
            @Valid @RequestBody CategoriaRequestDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoriaService.guardar(dto));
    }

    // Lista todas las categorias.
    @GetMapping
    @Operation(summary = "Listar categorias")
    public ResponseEntity<List<CategoriaResponseDto>> listar() {

        return ResponseEntity.ok(categoriaService.listar());
    }

    // Consulta una categoria por su ID.
    @GetMapping("/{id}")
    @Operation(summary = "Buscar categoria por ID")
    public ResponseEntity<CategoriaResponseDto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(categoriaService.buscarPorId(id));
    }

    // Actualiza los datos de una categoria.
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoria")
    public ResponseEntity<CategoriaResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CategoriaRequestDto dto) {

        return ResponseEntity.ok(categoriaService.actualizar(id, dto));
    }

    // Elimina una categoria sin productos asociados.
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar categoria",
            description = "Solo permite eliminar categorias sin productos asociados"
    )
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        categoriaService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}