package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.Bodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BodegaRepository extends JpaRepository<Bodega, Long> {




    boolean existsByCiudadId(Long ciudadId);

    List<Bodega> findByEncargadoId(Long encargadoId);

}