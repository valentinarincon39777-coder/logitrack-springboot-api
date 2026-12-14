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
    public String generarToken(String correo) {

        return Jwts.builder()
                .setSubject(correo)
                .setIssuedAt(new Date())
                .setExpiration(
                        new Date(System.currentTimeMillis() + EXPIRACION)
                )
                .signWith(obtenerClave(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Valida el token y obtiene el correo del usuario.
    public String validarToken(String token) {

        try {
            return Jwts.parserBuilder()
                    .setSigningKey(obtenerClave())
                    .build()
                    .parseClaimsJws(token)
                    .getBody()
                    .getSubject();

        } catch (Exception ex) {

            return null;
        }
    }
}