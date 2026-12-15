package com.logitrack.logitrack.security;

import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.EstadoUsuario;
import com.logitrack.logitrack.model.enums.Rol;
import com.logitrack.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioAutenticado {

    private final UsuarioRepository usuarioRepository;

    // Obtiene el usuario autenticado actualmente.
    public Usuario obtener() {

        Authentication autenticacion = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacion == null
                || !autenticacion.isAuthenticated()
                || "anonymousUser".equals(autenticacion.getPrincipal())) {

            throw new BadCredentialsException(
                    "No hay un usuario autenticado");
        }

        Long usuarioId;

        try {
            usuarioId = Long.valueOf(autenticacion.getName());

        } catch (NumberFormatException ex) {

            throw new BadCredentialsException(
                    "Identidad del usuario no valida");
        }

        Usuario usuario = usuarioRepository
                .findById(usuarioId)
                .orElseThrow(() -> new BadCredentialsException(
                        "Usuario autenticado no encontrado"));

        if (usuario.getEstado() != EstadoUsuario.ACTIVO) {

            throw new AccessDeniedException(
                    "El usuario no esta activo");
        }

        return usuario;
    }

    // Comprueba que el usuario autenticado sea administrador.
    public Usuario obtenerAdmin() {

        Usuario usuario = obtener();

        if (usuario.getRol() != Rol.ADMIN) {

            throw new AccessDeniedException(
                    "Esta operacion requiere permisos de administrador");
        }

        return usuario;
    }
}