
package com.logitrack.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "inventario",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inventario_producto_bodega",
                        columnNames = {"producto_id", "bodega_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad = 0;

    @Column(
            name = "fecha_actualizacion",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private LocalDateTime fechaActualizacion;
}
