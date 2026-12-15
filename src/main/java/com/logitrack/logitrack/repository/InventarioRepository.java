package com.logitrack.logitrack.repository;

import com.logitrack.logitrack.model.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import com.logitrack.logitrack.dto.response.StockTotalProductoResponseDto;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    Optional<Inventario> findByProductoIdAndBodegaId(
            Long productoId,
            Long bodegaId
    );

    List<Inventario> findByBodegaId(Long bodegaId);

    List<Inventario> findByProductoId(Long productoId);

    List<Inventario> findByCantidadLessThan(Integer cantidad);

    boolean existsByProductoId(Long productoId);

    boolean existsByBodegaId(Long bodegaId);

    @Query("""
        SELECT COALESCE(SUM(i.cantidad), 0)
        FROM Inventario i
        WHERE i.bodega.id = :bodegaId
        """)
    Long sumarCantidadPorBodega(Long bodegaId);





    @Query("""
    SELECT new com.logitrack.logitrack.dto.response.StockTotalProductoResponseDto(
        p.id,
        p.codigo,
        p.nombre,
        CAST(COALESCE(SUM(i.cantidad), 0) AS Long)
    )
    FROM Producto p
    LEFT JOIN Inventario i ON i.producto.id = p.id
    GROUP BY p.id, p.codigo, p.nombre
    ORDER BY p.nombre
    """)
    List<StockTotalProductoResponseDto> stockTotalPorProducto();




    List<Inventario> findByBodegaIdAndCantidadLessThan(
            Long bodegaId, Integer cantidad);



}