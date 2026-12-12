package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.Movimiento;
import com.logitrack.logitrack.model.enums.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findByUsuarioId(Long usuarioId);

    List<Movimiento> findByTipo(TipoMovimiento tipo);

    List<Movimiento> findByFechaBetween(
            LocalDateTime inicio,
            LocalDateTime fin
    );


    List<Movimiento> findByBodegaOrigenIdOrBodegaDestinoId(
            Long origenId,
            Long destinoId
    );

    boolean existsByBodegaOrigenIdOrBodegaDestinoId(
            Long origenId,
            Long destinoId
    );

}