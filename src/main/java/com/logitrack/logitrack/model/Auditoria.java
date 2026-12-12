
package com.logitrack.logitrack.model;

import com.logitrack.logitrack.model.enums.TipoOperacionAuditoria;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "auditoria")
@Getter
@Setter
@NoArgsConstructor
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "tipo_operacion",
            nullable = false,
            columnDefinition = "enum('INSERT','UPDATE','DELETE')"
    )
    private TipoOperacionAuditoria tipoOperacion;

    @CreationTimestamp
    @Column(name = "fecha", nullable = false, updatable = false)
    private LocalDateTime fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(
            name = "entidad_afectada",
            nullable = false,
            length = 100
    )
    private String entidadAfectada;

    @Column(name = "registro_afectado_id", nullable = false)
    private Long registroAfectadoId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "valores_anteriores", columnDefinition = "json")
    private String valoresAnteriores;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "valores_nuevos", columnDefinition = "json")
    private String valoresNuevos;
}
