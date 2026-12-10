
package com.logitrack.logitrack.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "usuario_bodega",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_usuario_bodega",
                        columnNames = {"usuario_id", "bodega_id"}
                ),
                @UniqueConstraint(
                        name = "uk_usuario_bodega_usuario",
                        columnNames = {"usuario_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
public class UsuarioBodega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    @Column(name = "fecha_asignacion", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaAsignacion;
}
