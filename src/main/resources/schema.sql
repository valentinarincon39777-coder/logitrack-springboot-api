
-- =====================================================
-- LOGITRACK
-- Sistema de gestion y auditoria de bodegas
-- Base de datos: MySQL 8.0.16+
-- =====================================================

CREATE DATABASE IF NOT EXISTS logitrack
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE logitrack;


-- =====================================================
-- 1. DEPARTAMENTO
-- =====================================================

CREATE TABLE departamento (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,

                              nombre VARCHAR(100) NOT NULL,

                              CONSTRAINT uk_departamento_nombre
                                  UNIQUE (nombre)
) ENGINE=InnoDB;


-- =====================================================
-- 2. CIUDAD
-- =====================================================

CREATE TABLE ciudad (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,

                        nombre VARCHAR(100) NOT NULL,

                        departamento_id BIGINT NOT NULL,

                        CONSTRAINT fk_ciudad_departamento
                            FOREIGN KEY (departamento_id)
                                REFERENCES departamento(id)
                                ON DELETE RESTRICT
                                ON UPDATE CASCADE,

                        CONSTRAINT uk_ciudad_departamento
                            UNIQUE (nombre, departamento_id)
) ENGINE=InnoDB;


-- =====================================================
-- 3. USUARIO
-- =====================================================

CREATE TABLE usuario (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,

                         nombre VARCHAR(100) NOT NULL,

                         apellido VARCHAR(100) NOT NULL,

                         direccion VARCHAR(200) NOT NULL,

                         correo VARCHAR(150) NOT NULL,

                         contrasena VARCHAR(255) NOT NULL,

                         rol ENUM('ADMIN', 'EMPLEADO')
        NOT NULL DEFAULT 'EMPLEADO',

                         estado ENUM('PENDIENTE', 'ACTIVO', 'INACTIVO')
        NOT NULL DEFAULT 'PENDIENTE',

                         fecha_registro DATETIME NOT NULL
                             DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT uk_usuario_correo
                             UNIQUE (correo)
) ENGINE=InnoDB;


-- =====================================================
-- 4. BODEGA
-- =====================================================

CREATE TABLE bodega (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,

                        nombre VARCHAR(120) NOT NULL,

                        direccion VARCHAR(200) NOT NULL,

                        capacidad INT NOT NULL,

                        ciudad_id BIGINT NOT NULL,

                        encargado_id BIGINT NULL,

                        CONSTRAINT chk_bodega_capacidad
                            CHECK (capacidad > 0),

                        CONSTRAINT fk_bodega_ciudad
                            FOREIGN KEY (ciudad_id)
                                REFERENCES ciudad(id)
                                ON DELETE RESTRICT
                                ON UPDATE CASCADE,

                        CONSTRAINT fk_bodega_encargado
                            FOREIGN KEY (encargado_id)
                                REFERENCES usuario(id)
                                ON DELETE RESTRICT
                                ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =====================================================
-- 5. USUARIO_BODEGA
-- Asignacion de empleados a bodegas
-- =====================================================

CREATE TABLE usuario_bodega (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                usuario_id BIGINT NOT NULL,

                                bodega_id BIGINT NOT NULL,

                                fecha_asignacion DATETIME NOT NULL
                                    DEFAULT CURRENT_TIMESTAMP,

                                CONSTRAINT uk_usuario_bodega
                                    UNIQUE (usuario_id, bodega_id),

                                CONSTRAINT fk_ub_usuario
                                    FOREIGN KEY (usuario_id)
                                        REFERENCES usuario(id)
                                        ON DELETE RESTRICT
                                        ON UPDATE CASCADE,

                                CONSTRAINT fk_ub_bodega
                                    FOREIGN KEY (bodega_id)
                                        REFERENCES bodega(id)
                                        ON DELETE RESTRICT
                                        ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =====================================================
-- 6. CATEGORIA
-- =====================================================

CREATE TABLE categoria (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,

                           nombre VARCHAR(100) NOT NULL,

                           descripcion VARCHAR(255),

                           CONSTRAINT uk_categoria_nombre
                               UNIQUE (nombre)
) ENGINE=InnoDB;


-- =====================================================
-- 7. PRODUCTO
-- Catalogo general sin duplicar productos por bodega
-- =====================================================

CREATE TABLE producto (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,

                          codigo VARCHAR(50) NOT NULL,

                          nombre VARCHAR(150) NOT NULL,

                          descripcion VARCHAR(255),

                          precio DECIMAL(12,2) NOT NULL,

                          categoria_id BIGINT NOT NULL,

                          CONSTRAINT uk_producto_codigo
                              UNIQUE (codigo),

                          CONSTRAINT chk_producto_precio
                              CHECK (precio >= 0),

                          CONSTRAINT fk_producto_categoria
                              FOREIGN KEY (categoria_id)
                                  REFERENCES categoria(id)
                                  ON DELETE RESTRICT
                                  ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =====================================================
-- 8. INVENTARIO
-- Relacion producto - bodega con cantidades
-- =====================================================

CREATE TABLE inventario (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,

                            producto_id BIGINT NOT NULL,

                            bodega_id BIGINT NOT NULL,

                            cantidad INT NOT NULL DEFAULT 0,

                            fecha_actualizacion DATETIME NOT NULL
                                                  DEFAULT CURRENT_TIMESTAMP
                                ON UPDATE CURRENT_TIMESTAMP,

                            CONSTRAINT chk_inventario_cantidad
                                CHECK (cantidad >= 0),

                            CONSTRAINT uk_inventario_producto_bodega
                                UNIQUE (producto_id, bodega_id),

                            CONSTRAINT fk_inventario_producto
                                FOREIGN KEY (producto_id)
                                    REFERENCES producto(id)
                                    ON DELETE RESTRICT
                                    ON UPDATE CASCADE,

                            CONSTRAINT fk_inventario_bodega
                                FOREIGN KEY (bodega_id)
                                    REFERENCES bodega(id)
                                    ON DELETE RESTRICT
                                    ON UPDATE CASCADE
) ENGINE=InnoDB;


-- =====================================================
-- 9. MOVIMIENTO
-- Cabecera de entradas, salidas y transferencias
-- =====================================================

CREATE TABLE movimiento (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,

                            tipo ENUM(
        'ENTRADA',
        'SALIDA',
        'TRANSFERENCIA'
    ) NOT NULL,

                            fecha DATETIME NOT NULL
                                DEFAULT CURRENT_TIMESTAMP,

                            usuario_id BIGINT NOT NULL,

                            bodega_origen_id BIGINT NULL,

                            bodega_destino_id BIGINT NULL,

                            observacion VARCHAR(500),

                            CONSTRAINT fk_movimiento_usuario
                                FOREIGN KEY (usuario_id)
                                    REFERENCES usuario(id)
                                    ON DELETE RESTRICT
                                    ON UPDATE CASCADE,

                            CONSTRAINT fk_movimiento_origen
                                FOREIGN KEY (bodega_origen_id)
                                    REFERENCES bodega(id)
                                    ON DELETE RESTRICT
                                    ON UPDATE RESTRICT,

                            CONSTRAINT fk_movimiento_destino
                                FOREIGN KEY (bodega_destino_id)
                                    REFERENCES bodega(id)
                                    ON DELETE RESTRICT
                                    ON UPDATE RESTRICT,



                            CONSTRAINT chk_movimiento_bodegas
                                CHECK (
                                    (tipo = 'ENTRADA'
                                        AND bodega_origen_id IS NULL
                                        AND bodega_destino_id IS NOT NULL)

                                        OR

                                    (tipo = 'SALIDA'
                                        AND bodega_origen_id IS NOT NULL
                                        AND bodega_destino_id IS NULL)

                                        OR

                                    (tipo = 'TRANSFERENCIA'
                                        AND bodega_origen_id IS NOT NULL
                                        AND bodega_destino_id IS NOT NULL
                                        AND bodega_origen_id <> bodega_destino_id)
                                    ),

                            INDEX idx_movimiento_fecha (fecha),

                            INDEX idx_movimiento_tipo_fecha (tipo, fecha)

) ENGINE=InnoDB;


-- =====================================================
-- 10. DETALLE_MOVIMIENTO
-- Productos y cantidades de cada movimiento
-- =====================================================

CREATE TABLE detalle_movimiento (
                                    id BIGINT AUTO_INCREMENT PRIMARY KEY,

                                    movimiento_id BIGINT NOT NULL,

                                    producto_id BIGINT NOT NULL,

                                    cantidad INT NOT NULL,

                                    CONSTRAINT chk_detalle_cantidad
                                        CHECK (cantidad > 0),

                                    CONSTRAINT uk_detalle_movimiento_producto
                                        UNIQUE (movimiento_id, producto_id),

                                    CONSTRAINT fk_detalle_movimiento
                                        FOREIGN KEY (movimiento_id)
                                            REFERENCES movimiento(id)
                                            ON DELETE RESTRICT
                                            ON UPDATE CASCADE,

                                    CONSTRAINT fk_detalle_producto
                                        FOREIGN KEY (producto_id)
                                            REFERENCES producto(id)
                                            ON DELETE RESTRICT
                                            ON UPDATE CASCADE

) ENGINE=InnoDB;


-- =====================================================
-- 11. AUDITORIA
-- Historial de cambios realizados
-- =====================================================

CREATE TABLE auditoria (
                           id BIGINT AUTO_INCREMENT PRIMARY KEY,

                           tipo_operacion ENUM(
        'INSERT',
        'UPDATE',
        'DELETE'
    ) NOT NULL,

                           fecha DATETIME NOT NULL
                               DEFAULT CURRENT_TIMESTAMP,

                           usuario_id BIGINT NOT NULL,

                           entidad_afectada VARCHAR(100) NOT NULL,

                           registro_afectado_id BIGINT NOT NULL,

                           valores_anteriores JSON NULL,

                           valores_nuevos JSON NULL,

                           CONSTRAINT fk_auditoria_usuario
                               FOREIGN KEY (usuario_id)
                                   REFERENCES usuario(id)
                                   ON DELETE RESTRICT
                                   ON UPDATE CASCADE,

                           CONSTRAINT chk_auditoria_valores
                               CHECK (
                                   (tipo_operacion = 'INSERT'
                                       AND valores_anteriores IS NULL
                                       AND valores_nuevos IS NOT NULL)

                                       OR

                                   (tipo_operacion = 'UPDATE'
                                       AND valores_anteriores IS NOT NULL
                                       AND valores_nuevos IS NOT NULL)

                                       OR

                                   (tipo_operacion = 'DELETE'
                                       AND valores_anteriores IS NOT NULL
                                       AND valores_nuevos IS NULL)
                                   ),

                           INDEX idx_auditoria_fecha (fecha),

                           INDEX idx_auditoria_usuario_fecha (usuario_id, fecha),

                           INDEX idx_auditoria_operacion (tipo_operacion),

                           INDEX idx_auditoria_entidad (
        entidad_afectada,
        registro_afectado_id
    )

) ENGINE=InnoDB;


-- =====================================================
-- FIN DEL SCRIPT
-- =====================================================

SHOW TABLES;


USE logitrack;

ALTER TABLE usuario_bodega
    ADD CONSTRAINT uk_usuario_bodega_usuario
        UNIQUE (usuario_id);