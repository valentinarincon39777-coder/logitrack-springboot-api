package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.request.AprobacionUsuarioRequestDto;
import com.logitrack.logitrack.dto.request.UsuarioActualizarRequestDto;
import com.logitrack.logitrack.dto.response.UsuarioResponseDto;
import com.logitrack.logitrack.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios", description = "Gestion y aprobacion de usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    // Lista todos los usuarios registrados.
    @GetMapping
    @Operation(
            summary = "Listar usuarios",
            description = "Disponible exclusivamente para administradores"
    )
    public ResponseEntity<List<UsuarioResponseDto>> listar() {

        return ResponseEntity.ok(usuarioService.listar());
    }

    // Consulta un usuario por su identificador.
    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar usuario por ID",
            description = "El administrador puede consultar cualquier usuario y el empleado su propio perfil"
    )
    public ResponseEntity<UsuarioResponseDto> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    // Lista las solicitudes pendientes de aprobacion.
    @GetMapping("/pendientes")
    @Operation(
            summary = "Listar solicitudes pendientes",
            description = "Disponible exclusivamente para administradores"
    )
    public ResponseEntity<List<UsuarioResponseDto>> listarPendientes() {

        return ResponseEntity.ok(usuarioService.listarPendientes());
    }

    // Aprueba una solicitud y asigna una bodega al empleado.
    @PutMapping("/{id}/aprobar")
    @Operation(
            summary = "Aprobar usuario",
            description = "Activa al empleado y le asigna una bodega"
    )
    public ResponseEntity<UsuarioResponseDto> aprobar(
            @PathVariable Long id,
            @Valid @RequestBody AprobacionUsuarioRequestDto dto) {

        return ResponseEntity.ok(usuarioService.aprobar(id, dto));
    }

    // Rechaza y elimina una solicitud pendiente.
    @DeleteMapping("/{id}/rechazar")
    @Operation(
            summary = "Rechazar solicitud",
            description = "Elimina una solicitud de registro pendiente"
    )
    public ResponseEntity<Void> rechazar(
            @PathVariable Long id) {

        usuarioService.rechazar(id);

        return ResponseEntity.noContent().build();
    }

    // Actualiza los datos de un usuario.
    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar usuario",
            description = "Permite al administrador modificar los datos de un usuario"
    )
    public ResponseEntity<UsuarioResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioActualizarRequestDto dto) {

        return ResponseEntity.ok(usuarioService.actualizar(id, dto));
    }

    // Reasigna un empleado a otra bodega.
    @PutMapping("/{id}/bodega")
    @Operation(
            summary = "Reasignar bodega",
            description = "Cambia la bodega asignada a un empleado activo"
    )
    public ResponseEntity<UsuarioResponseDto> reasignarBodega(
            @PathVariable Long id,
            @Valid @RequestBody AprobacionUsuarioRequestDto dto) {

        return ResponseEntity.ok(
                usuarioService.reasignarBodega(id, dto));
    }

    // Desactiva un empleado y retira su asignacion.
    @PutMapping("/{id}/desactivar")
    @Operation(
            summary = "Desactivar empleado",
            description = "Desactiva al empleado conservando su historial de operaciones"
    )
    public ResponseEntity<Void> desactivar(
            @PathVariable Long id) {

        usuarioService.desactivar(id);

        return ResponseEntity.noContent().build();
    }
}
