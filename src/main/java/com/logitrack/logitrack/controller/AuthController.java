package com.logitrack.logitrack.controller;

import com.logitrack.logitrack.dto.request.LoginRequestDto;
import com.logitrack.logitrack.dto.request.RegistroRequestDto;
import com.logitrack.logitrack.dto.response.LoginResponseDto;
import com.logitrack.logitrack.dto.response.UsuarioResponseDto;
import com.logitrack.logitrack.service.AuthService;
import com.logitrack.logitrack.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Inicio de sesion y registro de usuarios")
public class AuthController {

    private final AuthService authService;
    private final UsuarioService usuarioService;

    // Inicia sesion y devuelve el token JWT.
    @PostMapping("/login")
    @SecurityRequirements
    @Operation(
            summary = "Iniciar sesion",
            description = "Valida las credenciales de un usuario activo y genera un token JWT"
    )
    public ResponseEntity<LoginResponseDto> login(
            @Valid @RequestBody LoginRequestDto dto) {

        return ResponseEntity.ok(authService.login(dto));
    }

    // Registra una solicitud de usuario pendiente de aprobacion.
    @PostMapping("/register")
    @SecurityRequirements
    @Operation(
            summary = "Solicitar registro",
            description = "Registra un empleado pendiente de aprobacion por un administrador"
    )
    public ResponseEntity<UsuarioResponseDto> registrar(
            @Valid @RequestBody RegistroRequestDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(usuarioService.registrar(dto));
    }
}