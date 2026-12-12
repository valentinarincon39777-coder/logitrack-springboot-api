
package com.logitrack.logitrack.model;

import com.logitrack.logitrack.model.enums.EstadoUsuario;
import com.logitrack.logitrack.model.enums.Rol;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 100)
    private String apellido;

    @Column(name = "direccion", nullable = false, length = 200)
    private String direccion;

    @Column(name = "correo", nullable = false,
            unique = true, length = 150)
    private String correo;

    @Column(name = "contrasena", nullable = false, length = 255)
    private String contrasena;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false,
            columnDefinition = "enum('ADMIN','EMPLEADO')")
    private Rol rol = Rol.EMPLEADO;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false,
            columnDefinition = "enum('PENDIENTE','ACTIVO','INACTIVO')")
    private EstadoUsuario estado = EstadoUsuario.PENDIENTE;

    @CreationTimestamp
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;
}
