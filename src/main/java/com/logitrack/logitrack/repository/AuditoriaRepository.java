package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.Auditoria;
import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findByUsuarioId(Long usuarioId);

    List<Auditoria> findByTipoOperacion(TipoOperacionAuditoria tipoOperacion);

    List<Auditoria> findByEntidadAfectada(String entidadAfectada);

    List<Auditoria> findByFechaBetween(
            LocalDateTime inicio,
            LocalDateTime fin
    );

}