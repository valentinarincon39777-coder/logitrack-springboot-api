package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.response.InventarioResponseDto;
import com.logitrack.logitrack.dto.response.StockTotalProductoResponseDto;
import com.logitrack.logitrack.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventarios")
@RequiredArgsConstructor
@Tag(name = "Inventario", description = "Consulta de existencias de productos")
public class InventarioController {

    private final InventarioService inventarioService;

    // Lista el inventario disponible para el usuario autenticado.
    @GetMapping
    @Operation(
            summary = "Listar inventario",
            description = "El administrador consulta todo el inventario y el empleado solo el de su bodega"
    )
    public ResponseEntity<List<InventarioResponseDto>> listar() {

        return ResponseEntity.ok(inventarioService.listar());
    }

    // Consulta las existencias de una bodega.
    @GetMapping("/bodega/{bodegaId}")
    @Operation(summary = "Consultar inventario por bodega")
    public ResponseEntity<List<InventarioResponseDto>> listarPorBodega(
            @PathVariable Long bodegaId) {

        return ResponseEntity.ok(
                inventarioService.listarPorBodega(bodegaId));
    }

    // Consulta las existencias de un producto.
    @GetMapping("/producto/{productoId}")
    @Operation(summary = "Consultar inventario por producto")
    public ResponseEntity<List<InventarioResponseDto>> listarPorProducto(
            @PathVariable Long productoId) {

        return ResponseEntity.ok(
                inventarioService.listarPorProducto(productoId));
    }

    // Lista las existencias inferiores a diez unidades.
    @GetMapping("/stock-bajo")
    @Operation(
            summary = "Consultar stock bajo",
            description = "Lista los registros de inventario con menos de 10 unidades"
    )
    public ResponseEntity<List<InventarioResponseDto>> listarStockBajo() {

        return ResponseEntity.ok(inventarioService.listarStockBajo());
    }

    // Consulta el stock total de cada producto en la empresa.
    @GetMapping("/stock-total")
    @Operation(
            summary = "Consultar stock total por producto",
            description = "Disponible exclusivamente para administradores"
    )
    public ResponseEntity<List<StockTotalProductoResponseDto>> stockTotalPorProducto() {

        return ResponseEntity.ok(
                inventarioService.stockTotalPorProducto());
    }
}