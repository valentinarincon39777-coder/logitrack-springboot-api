package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.response.AuditoriaResponseDto;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import com.logitrack.logitrack.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/auditorias")
@RequiredArgsConstructor
@Tag(name = "Auditorias", description = "Consulta del historial de operaciones del sistema")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    // Lista todas las auditorias registradas.
    @GetMapping
    @Operation(summary = "Listar auditorias")
    public ResponseEntity<List<AuditoriaResponseDto>> listar() {

        return ResponseEntity.ok(auditoriaService.listar());
    }

    // Lista las auditorias realizadas por un usuario.
    @GetMapping("/usuario/{usuarioId}")
    @Operation(summary = "Listar auditorias por usuario")
    public ResponseEntity<List<AuditoriaResponseDto>> listarPorUsuario(
            @PathVariable Long usuarioId) {

        return ResponseEntity.ok(
                auditoriaService.listarPorUsuario(usuarioId));
    }

    // Lista las auditorias segun el tipo de operacion.
    @GetMapping("/operacion/{tipoOperacion}")
    @Operation(
            summary = "Listar auditorias por operacion",
            description = "Permite filtrar por INSERT, UPDATE o DELETE"
    )
    public ResponseEntity<List<AuditoriaResponseDto>> listarPorOperacion(
            @PathVariable TipoOperacionAuditoria tipoOperacion) {

        return ResponseEntity.ok(
                auditoriaService.listarPorOperacion(tipoOperacion));
    }

    // Lista las auditorias de una entidad.
    @GetMapping("/entidad/{entidad}")
    @Operation(summary = "Listar auditorias por entidad")
    public ResponseEntity<List<AuditoriaResponseDto>> listarPorEntidad(
            @PathVariable String entidad) {

        return ResponseEntity.ok(
                auditoriaService.listarPorEntidad(entidad));
    }

    // Lista las auditorias dentro de un rango de fechas.
    @GetMapping("/fechas")
    @Operation(summary = "Listar auditorias por rango de fechas")
    public ResponseEntity<List<AuditoriaResponseDto>> listarPorFechas(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fin) {

        return ResponseEntity.ok(
                auditoriaService.listarPorFechas(inicio, fin));
    }
}