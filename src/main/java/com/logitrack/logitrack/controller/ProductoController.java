package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.request.ProductoRequestDto;
import com.logitrack.logitrack.dto.response.ProductoResponseDto;
import com.logitrack.logitrack.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Gestion del catalogo de productos")
public class ProductoController {

    private final ProductoService productoService;

    // Registra un producto en el catalogo.
    @PostMapping
    @Operation(
            summary = "Crear producto",
            description = "Registra un producto sin modificar las existencias del inventario"
    )
    public ResponseEntity<ProductoResponseDto> guardar(
            @Valid @RequestBody ProductoRequestDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productoService.guardar(dto));
    }

    // Lista todos los productos.
    @GetMapping
    @Operation(summary = "Listar productos")
    public ResponseEntity<List<ProductoResponseDto>> listar() {

        return ResponseEntity.ok(productoService.listar());
    }

    // Consulta un producto por su ID.
    @GetMapping("/{id}")
    @Operation(summary = "Buscar producto por ID")
    public ResponseEntity<ProductoResponseDto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(productoService.buscarPorId(id));
    }

    // Lista los productos de una categoria.
    @GetMapping("/categoria/{categoriaId}")
    @Operation(summary = "Listar productos por categoria")
    public ResponseEntity<List<ProductoResponseDto>> listarPorCategoria(
            @PathVariable Long categoriaId) {

        return ResponseEntity.ok(
                productoService.listarPorCategoria(categoriaId));
    }

    // Actualiza los datos de un producto.
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto")
    public ResponseEntity<ProductoResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequestDto dto) {

        return ResponseEntity.ok(productoService.actualizar(id, dto));
    }

    // Elimina un producto sin referencias en inventario o movimientos.
    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar producto",
            description = "Solo permite eliminar productos sin referencias en inventario o movimientos"
    )
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {

        productoService.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}