package com.logitrack.logitrack.security;

import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.EstadoUsuario;
import com.logitrack.logitrack.repository.UsuarioRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.GenericFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtFilter extends GenericFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    // Valida el token e identifica al usuario de la peticion.
    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest http = (HttpServletRequest) request;

        String header = http.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {

            String token = header.substring(7);

            Long usuarioId = jwtService.validarToken(token);

            if (usuarioId != null) {

                Usuario usuario = usuarioRepository
                        .findById(usuarioId)
                        .orElse(null);

                if (usuario != null
                        && usuario.getEstado() == EstadoUsuario.ACTIVO) {

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    usuario.getId().toString(),
                                    null,
                                    List.of(new SimpleGrantedAuthority(
                                            "ROLE_" + usuario.getRol().name()))
                            );

                    SecurityContextHolder.getContext()
                            .setAuthentication(auth);
                }
            }
        }

        chain.doFilter(request, response);
    }
}
