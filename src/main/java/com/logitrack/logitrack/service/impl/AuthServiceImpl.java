package com.logitrack.logitrack.service.impl;

import com.logitrack.logitrack.dto.request.LoginRequestDto;
import com.logitrack.logitrack.dto.response.LoginResponseDto;
import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.UsuarioBodega;
import com.logitrack.logitrack.model.enums.EstadoUsuario;
import com.logitrack.logitrack.model.enums.Rol;
import com.logitrack.logitrack.repository.UsuarioBodegaRepository;
import com.logitrack.logitrack.repository.UsuarioRepository;
import com.logitrack.logitrack.security.JwtService;
import com.logitrack.logitrack.service.AuthService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioBodegaRepository usuarioBodegaRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    // Valida las credenciales y genera el token de acceso.
    @Override
    public LoginResponseDto login(LoginRequestDto dto) {

        Usuario usuario = usuarioRepository
                .findByCorreo(dto.correo())
                .orElseThrow(() -> new BadCredentialsException(
                        "Credenciales incorrectas"));

        if (!passwordEncoder.matches(
                dto.contrasena(), usuario.getContrasena())) {

            throw new BadCredentialsException(
                    "Credenciales incorrectas");
        }

        if (usuario.getEstado() == EstadoUsuario.PENDIENTE) {

            throw new AccessDeniedException(
                    "La solicitud de registro esta pendiente");
        }

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {

            throw new AccessDeniedException(
                    "El usuario no se encuentra activo");
        }

        Long bodegaId = null;

        if (usuario.getRol() == Rol.EMPLEADO) {

            UsuarioBodega asignacion = usuarioBodegaRepository
                    .findByUsuarioId(usuario.getId())
                    .orElseThrow(() -> new AccessDeniedException(
                            "El empleado no tiene una bodega asignada"));

            bodegaId = asignacion.getBodega().getId();
        }

        String token = jwtService.generarToken(usuario.getCorreo());

        return new LoginResponseDto(
                token,
                usuario.getId(),
                usuario.getNombre(),
                usuario.getRol().name(),
                bodegaId
        );
    }
}