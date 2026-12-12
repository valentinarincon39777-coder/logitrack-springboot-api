package com.logitrack.logitrack.security;

import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsuarioAutenticado {

    private final UsuarioRepository usuarioRepository;

    public Usuario obtener() {>

        Authentication autenticacion = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacion == null
                || !autenticacion.isAuthenticated()
                || "anonymousUser".equals(autenticacion.getPrincipal())) {

            throw new IllegalStateException("No hay un usuario autenticado");
        }

        String correo = autenticacion.getName();

        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() ->
                        new IllegalStateException("Usuario autenticado no encontrado"));
    }
}