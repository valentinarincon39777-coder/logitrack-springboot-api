package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.Ciudad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CiudadRepository extends JpaRepository<Ciudad, Long> {

    List<Ciudad> findByDepartamentoId(Long departamentoId);

    boolean existsByNombreAndDepartamentoId(
            String nombre,
            Long departamentoId
    );

    boolean existsByNombreAndDepartamentoIdAndIdNot(
            String nombre,
            Long departamentoId,
            Long id
    );

    boolean existsByDepartamentoId(Long departamentoId);

}