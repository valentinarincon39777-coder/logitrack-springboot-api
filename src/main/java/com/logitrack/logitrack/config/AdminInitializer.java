package com.logitrack.logitrack.config;

import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.EstadoUsuario;
import com.logitrack.logitrack.model.enums.Rol;
import com.logitrack.logitrack.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.correo}")
    private String correo;

    @Value("${admin.contrasena}")
    private String contrasena;

    // Crea el administrador inicial si no existe ninguno.
    @Override
    public void run(String... args) {

        if (usuarioRepository.existsByRol(Rol.ADMIN)) {
            return;
        }

        if (correo.isBlank() || contrasena.isBlank()) {
            throw new IllegalStateException(
                    "Debe configurar las credenciales del administrador");
        }

        if (contrasena.length() < 12
                || contrasena.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "La contrasena del administrador no cumple la longitud requerida");
        }

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new IllegalStateException(
                    "El correo del administrador ya se encuentra registrado");
        }

        Usuario admin = new Usuario();

        admin.setNombre("Administrador");
        admin.setApellido("LogiTrack");
        admin.setDireccion("Oficina central");
        admin.setCorreo(correo);
        admin.setContrasena(passwordEncoder.encode(contrasena));
        admin.setRol(Rol.ADMIN);
        admin.setEstado(EstadoUsuario.ACTIVO);

        usuarioRepository.save(admin);

        System.out.println("Administrador inicial creado correctamente");
    }
}