package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.Usuario;
import com.logitrack.logitrack.model.enums.EstadoUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import com.logitrack.logitrack.model.enums.Rol;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);

    boolean existsByCorreo(String correo);

    List<Usuario> findByEstado(EstadoUsuario estado);


    boolean existsByCorreoAndIdNot(String correo, Long id);

    boolean existsByRol(Rol rol);


}