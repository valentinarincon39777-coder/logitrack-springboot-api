package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.DetalleMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.logitrack.logitrack.dto.response.ProductoMasMovidoResponseDto;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Repository
public interface DetalleMovimientoRepository extends JpaRepository<DetalleMovimiento, Long> {

    List<DetalleMovimiento> findByMovimientoId(Long movimientoId);

    List<DetalleMovimiento> findByProductoId(Long productoId);


    boolean existsByProductoId(Long productoId);

    @Query("""
        SELECT new com.logitrack.logitrack.dto.response.ProductoMasMovidoResponseDto(
            p.id,
            p.codigo,
            p.nombre,
            SUM(d.cantidad)
        )
        FROM DetalleMovimiento d
        JOIN d.producto p
        GROUP BY p.id, p.codigo, p.nombre
        ORDER BY SUM(d.cantidad) DESC
        """)
    List<ProductoMasMovidoResponseDto> productosMasMovidos();

}