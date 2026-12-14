package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.Bodega;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;



import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;



@Repository
public interface BodegaRepository extends JpaRepository<Bodega, Long> {




    boolean existsByCiudadId(Long ciudadId);

    List<Bodega> findByEncargadoId(Long encargadoId);



    List<Bodega> findByCiudadId(Long ciudadId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Bodega b WHERE b.id = :id")
    Optional<Bodega> buscarPorIdConBloqueo(@Param("id") Long id);

}