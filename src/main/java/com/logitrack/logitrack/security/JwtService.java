package com.logitrack.logitrack.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    private static final long EXPIRACION = 1000L * 60 * 30;

    // Obtiene la clave utilizada para firmar los tokens.
    private Key obtenerClave() {

        return Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );
    }

    // Genera un token para el usuario autenticado.
    public String generarToken(Long usuarioId) {

        return Jwts.builder()
                .setSubject(usuarioId.toString())
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(System.currentTimeMillis() + EXPIRACION)
                )
                .signWith(obtenerClave(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Valida el token y obtiene el ID del usuario.
    public Long validarToken(String token) {

        try {

            String subject = Jwts.parserBuilder()
                    .setSigningKey(obtenerClave())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();

            return Long.valueOf(subject);

        } catch (Exception ex) {

            return null;
        }
    }
}