package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.UsuarioBodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioBodegaRepository extends JpaRepository<UsuarioBodega, Long> {

    Optional<UsuarioBodega> findByUsuarioId(Long usuarioId);

    boolean existsByUsuarioId(Long usuarioId);

    List<UsuarioBodega> findByBodegaId(Long bodegaId);

    boolean existsByBodegaId(Long bodegaId);

}