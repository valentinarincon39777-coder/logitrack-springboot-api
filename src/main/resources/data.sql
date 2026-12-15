-- LogiTrack S.A. | Datos de demostracion
-- Ejecutar UNA SOLA VEZ, despues de schema.sql y del primer arranque de Spring Boot.
-- Requisito: solo debe existir el ADMIN creado por AdminInitializer.
-- No contiene credenciales del administrador ni claves JWT.
-- Las cuentas de empleados son ficticias y sus claves se guardan como hashes BCrypt.
-- Los movimientos y auditorias de este archivo son datos simulados, no eventos reales de la API.
-- Si se produce un error, detener la ejecucion y ejecutar ROLLBACK antes de continuar.

USE logitrack;
SET NAMES utf8mb4;

SET @admin_id = (SELECT id FROM usuario WHERE rol = 'ADMIN' AND estado = 'ACTIVO' ORDER BY id LIMIT 1);
SET @fecha_datos = CURRENT_TIMESTAMP;
SELECT @admin_id AS administrador_inicial;

START TRANSACTION;

-- 1. Ubicaciones
-- Bogotá D.C. se registra como unidad territorial de nivel departamental.
INSERT INTO departamento (id, nombre) VALUES
                                          (1, 'Antioquia'),
                                          (2, 'Bogotá D.C.'),
                                          (3, 'Valle del Cauca');
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Departamento', 1, NULL, JSON_OBJECT('id', 1, 'nombre', 'Antioquia')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Departamento', 2, NULL, JSON_OBJECT('id', 2, 'nombre', 'Bogotá D.C.')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Departamento', 3, NULL, JSON_OBJECT('id', 3, 'nombre', 'Valle del Cauca'));

INSERT INTO ciudad (id, nombre, departamento_id) VALUES
                                                     (1, 'Medellín', 1),
                                                     (2, 'Bogotá', 2),
                                                     (3, 'Cali', 3);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Ciudad', 1, NULL, JSON_OBJECT('id', 1, 'nombre', 'Medellín', 'departamentoId', 1, 'nombreDepartamento', 'Antioquia')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Ciudad', 2, NULL, JSON_OBJECT('id', 2, 'nombre', 'Bogotá', 'departamentoId', 2, 'nombreDepartamento', 'Bogotá D.C.')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Ciudad', 3, NULL, JSON_OBJECT('id', 3, 'nombre', 'Cali', 'departamentoId', 3, 'nombreDepartamento', 'Valle del Cauca'));

-- 2. Bodegas (sin encargado inicialmente)
INSERT INTO bodega (id, nombre, direccion, capacidad, ciudad_id, encargado_id) VALUES
                                                                                   (1, 'Bodega Norte', 'Calle 45 # 20-10', 600, 1, NULL),
                                                                                   (2, 'Bodega Central', 'Avenida 68 # 32-15', 900, 2, NULL),
                                                                                   (3, 'Bodega Cali', 'Calle 25 # 40-18', 450, 3, NULL);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Bodega', 1, NULL, JSON_OBJECT('id', 1, 'nombre', 'Bodega Norte', 'direccion', 'Calle 45 # 20-10', 'capacidad', 600, 'ciudadId', 1, 'nombreCiudad', 'Medellín', 'nombreDepartamento', 'Antioquia', 'encargadoId', NULL, 'nombreEncargado', NULL)),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Bodega', 2, NULL, JSON_OBJECT('id', 2, 'nombre', 'Bodega Central', 'direccion', 'Avenida 68 # 32-15', 'capacidad', 900, 'ciudadId', 2, 'nombreCiudad', 'Bogotá', 'nombreDepartamento', 'Bogotá D.C.', 'encargadoId', NULL, 'nombreEncargado', NULL)),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Bodega', 3, NULL, JSON_OBJECT('id', 3, 'nombre', 'Bodega Cali', 'direccion', 'Calle 25 # 40-18', 'capacidad', 450, 'ciudadId', 3, 'nombreCiudad', 'Cali', 'nombreDepartamento', 'Valle del Cauca', 'encargadoId', NULL, 'nombreEncargado', NULL));

-- 3. Categorias y productos
INSERT INTO categoria (id, nombre, descripcion) VALUES
                                                    (1, 'Tecnología', 'Equipos y periféricos informáticos'),
                                                    (2, 'Mobiliario', 'Muebles de oficina'),
                                                    (3, 'Accesorios', 'Accesorios y conexiones eléctricas'),
                                                    (4, 'Electrodomésticos', 'Pequeños electrodomésticos');
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Categoria', 1, NULL, JSON_OBJECT('id', 1, 'nombre', 'Tecnología', 'descripcion', 'Equipos y periféricos informáticos')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Categoria', 2, NULL, JSON_OBJECT('id', 2, 'nombre', 'Mobiliario', 'descripcion', 'Muebles de oficina')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Categoria', 3, NULL, JSON_OBJECT('id', 3, 'nombre', 'Accesorios', 'descripcion', 'Accesorios y conexiones eléctricas')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Categoria', 4, NULL, JSON_OBJECT('id', 4, 'nombre', 'Electrodomésticos', 'descripcion', 'Pequeños electrodomésticos'));

INSERT INTO producto (id, codigo, nombre, descripcion, precio, categoria_id) VALUES
                                                                                 (1, 'PROD-001', 'Monitor Samsung', 'Monitor de 24 pulgadas', 150, 1),
                                                                                 (2, 'PROD-002', 'Teclado Logitech', 'Teclado USB', 45, 1),
                                                                                 (3, 'PROD-003', 'Mouse inalámbrico', 'Mouse óptico inalámbrico', 20, 1),
                                                                                 (4, 'PROD-004', 'Impresora HP', 'Impresora multifuncional', 180, 1),
                                                                                 (5, 'PROD-005', 'Escritorio', 'Escritorio de oficina', 120, 2),
                                                                                 (6, 'PROD-006', 'Silla ergonómica', 'Silla de oficina ajustable', 95, 2),
                                                                                 (7, 'PROD-007', 'Cable HDMI', 'Cable de 2 metros', 8, 3),
                                                                                 (8, 'PROD-008', 'Extensión eléctrica', 'Extensión de 3 tomas', 12, 3),
                                                                                 (9, 'PROD-009', 'Cafetera', 'Cafetera eléctrica', 60, 4),
                                                                                 (10, 'PROD-010', 'Licuadora', 'Licuadora doméstica', 40, 4);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 1, NULL, JSON_OBJECT('id', 1, 'codigo', 'PROD-001', 'nombre', 'Monitor Samsung', 'descripcion', 'Monitor de 24 pulgadas', 'precio', 150, 'categoriaId', 1, 'nombreCategoria', 'Tecnología')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 2, NULL, JSON_OBJECT('id', 2, 'codigo', 'PROD-002', 'nombre', 'Teclado Logitech', 'descripcion', 'Teclado USB', 'precio', 45, 'categoriaId', 1, 'nombreCategoria', 'Tecnología')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 3, NULL, JSON_OBJECT('id', 3, 'codigo', 'PROD-003', 'nombre', 'Mouse inalámbrico', 'descripcion', 'Mouse óptico inalámbrico', 'precio', 20, 'categoriaId', 1, 'nombreCategoria', 'Tecnología')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 4, NULL, JSON_OBJECT('id', 4, 'codigo', 'PROD-004', 'nombre', 'Impresora HP', 'descripcion', 'Impresora multifuncional', 'precio', 180, 'categoriaId', 1, 'nombreCategoria', 'Tecnología')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 5, NULL, JSON_OBJECT('id', 5, 'codigo', 'PROD-005', 'nombre', 'Escritorio', 'descripcion', 'Escritorio de oficina', 'precio', 120, 'categoriaId', 2, 'nombreCategoria', 'Mobiliario')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 6, NULL, JSON_OBJECT('id', 6, 'codigo', 'PROD-006', 'nombre', 'Silla ergonómica', 'descripcion', 'Silla de oficina ajustable', 'precio', 95, 'categoriaId', 2, 'nombreCategoria', 'Mobiliario')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 7, NULL, JSON_OBJECT('id', 7, 'codigo', 'PROD-007', 'nombre', 'Cable HDMI', 'descripcion', 'Cable de 2 metros', 'precio', 8, 'categoriaId', 3, 'nombreCategoria', 'Accesorios')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 8, NULL, JSON_OBJECT('id', 8, 'codigo', 'PROD-008', 'nombre', 'Extensión eléctrica', 'descripcion', 'Extensión de 3 tomas', 'precio', 12, 'categoriaId', 3, 'nombreCategoria', 'Accesorios')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 9, NULL, JSON_OBJECT('id', 9, 'codigo', 'PROD-009', 'nombre', 'Cafetera', 'descripcion', 'Cafetera eléctrica', 'precio', 60, 'categoriaId', 4, 'nombreCategoria', 'Electrodomésticos')),
                                                                                                                                          ('INSERT', @fecha_datos, @admin_id, 'Producto', 10, NULL, JSON_OBJECT('id', 10, 'codigo', 'PROD-010', 'nombre', 'Licuadora', 'descripcion', 'Licuadora doméstica', 'precio', 40, 'categoriaId', 4, 'nombreCategoria', 'Electrodomésticos'));

-- 4. Empleados de demostracion
-- Tres empleados activos (uno por bodega) y una solicitud pendiente.
INSERT INTO usuario (nombre, apellido, direccion, correo, contrasena, rol, estado, fecha_registro) VALUES
    ('Carlos', 'Ramirez', 'Calle 45, Medellín', 'carlos@logitrack.com', '$2y$10$tIqV.0pz1lO.bf49fSS2X.4SXpzGhL4nuBbKZ8OOQGZPqvXbjrJkq', 'EMPLEADO', 'PENDIENTE', @fecha_datos);
SET @empleado_1 = LAST_INSERT_ID();

INSERT INTO usuario (nombre, apellido, direccion, correo, contrasena, rol, estado, fecha_registro) VALUES
    ('Laura', 'Gómez', 'Calle 68, Bogotá', 'laura@logitrack.com', '$2y$10$yYl/rs6JfspEcHOAWch5xewGkxFJ1cGRYGQ49I2NXzPWS27lnqvLG', 'EMPLEADO', 'PENDIENTE', @fecha_datos);
SET @empleado_2 = LAST_INSERT_ID();

INSERT INTO usuario (nombre, apellido, direccion, correo, contrasena, rol, estado, fecha_registro) VALUES
    ('Andrés', 'Torres', 'Calle 25, Cali', 'andres@logitrack.com', '$2y$10$lsoQb8zoUUQxUaleiPxMvOQFaKEjsr1grjSkKt1Rk8WOLdgo.HBkW', 'EMPLEADO', 'PENDIENTE', @fecha_datos);
SET @empleado_3 = LAST_INSERT_ID();

INSERT INTO usuario (nombre, apellido, direccion, correo, contrasena, rol, estado, fecha_registro) VALUES
    ('Sofía', 'Vargas', 'Calle 18, Medellín', 'sofia@logitrack.com', '$2y$10$glgBhwENZu3QrrCtlUbqAeI4YiJ8XKzGouXz8b2jhC8r.3tD4xjAu', 'EMPLEADO', 'PENDIENTE', @fecha_datos);
SET @empleado_4 = LAST_INSERT_ID();

-- 5. Aprobaciones y encargados
UPDATE usuario SET estado = 'ACTIVO' WHERE id = @empleado_1;
INSERT INTO usuario_bodega (usuario_id, bodega_id, fecha_asignacion) VALUES
    (@empleado_1, 1, @fecha_datos);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
    ('UPDATE', @fecha_datos, @admin_id, 'Usuario', @empleado_1, JSON_OBJECT('id', @empleado_1, 'nombre', 'Carlos', 'apellido', 'Ramirez', 'direccion', 'Calle 45, Medellín', 'correo', 'carlos@logitrack.com', 'rol', 'EMPLEADO', 'estado', 'PENDIENTE', 'fechaRegistro', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'bodegaId', NULL, 'nombreBodega', NULL), JSON_OBJECT('id', @empleado_1, 'nombre', 'Carlos', 'apellido', 'Ramirez', 'direccion', 'Calle 45, Medellín', 'correo', 'carlos@logitrack.com', 'rol', 'EMPLEADO', 'estado', 'ACTIVO', 'fechaRegistro', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'bodegaId', 1, 'nombreBodega', 'Bodega Norte'));
UPDATE bodega SET encargado_id = @empleado_1 WHERE id = 1;
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
    ('UPDATE', @fecha_datos, @admin_id, 'Bodega', 1, JSON_OBJECT('id', 1, 'nombre', 'Bodega Norte', 'direccion', 'Calle 45 # 20-10', 'capacidad', 600, 'ciudadId', 1, 'nombreCiudad', 'Medellín', 'nombreDepartamento', 'Antioquia', 'encargadoId', NULL, 'nombreEncargado', NULL), JSON_OBJECT('id', 1, 'nombre', 'Bodega Norte', 'direccion', 'Calle 45 # 20-10', 'capacidad', 600, 'ciudadId', 1, 'nombreCiudad', 'Medellín', 'nombreDepartamento', 'Antioquia', 'encargadoId', @empleado_1, 'nombreEncargado', 'Carlos Ramirez'));

UPDATE usuario SET estado = 'ACTIVO' WHERE id = @empleado_2;
INSERT INTO usuario_bodega (usuario_id, bodega_id, fecha_asignacion) VALUES
    (@empleado_2, 2, @fecha_datos);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
    ('UPDATE', @fecha_datos, @admin_id, 'Usuario', @empleado_2, JSON_OBJECT('id', @empleado_2, 'nombre', 'Laura', 'apellido', 'Gómez', 'direccion', 'Calle 68, Bogotá', 'correo', 'laura@logitrack.com', 'rol', 'EMPLEADO', 'estado', 'PENDIENTE', 'fechaRegistro', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'bodegaId', NULL, 'nombreBodega', NULL), JSON_OBJECT('id', @empleado_2, 'nombre', 'Laura', 'apellido', 'Gómez', 'direccion', 'Calle 68, Bogotá', 'correo', 'laura@logitrack.com', 'rol', 'EMPLEADO', 'estado', 'ACTIVO', 'fechaRegistro', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'bodegaId', 2, 'nombreBodega', 'Bodega Central'));
UPDATE bodega SET encargado_id = @empleado_2 WHERE id = 2;
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
    ('UPDATE', @fecha_datos, @admin_id, 'Bodega', 2, JSON_OBJECT('id', 2, 'nombre', 'Bodega Central', 'direccion', 'Avenida 68 # 32-15', 'capacidad', 900, 'ciudadId', 2, 'nombreCiudad', 'Bogotá', 'nombreDepartamento', 'Bogotá D.C.', 'encargadoId', NULL, 'nombreEncargado', NULL), JSON_OBJECT('id', 2, 'nombre', 'Bodega Central', 'direccion', 'Avenida 68 # 32-15', 'capacidad', 900, 'ciudadId', 2, 'nombreCiudad', 'Bogotá', 'nombreDepartamento', 'Bogotá D.C.', 'encargadoId', @empleado_2, 'nombreEncargado', 'Laura Gómez'));

UPDATE usuario SET estado = 'ACTIVO' WHERE id = @empleado_3;
INSERT INTO usuario_bodega (usuario_id, bodega_id, fecha_asignacion) VALUES
    (@empleado_3, 3, @fecha_datos);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
    ('UPDATE', @fecha_datos, @admin_id, 'Usuario', @empleado_3, JSON_OBJECT('id', @empleado_3, 'nombre', 'Andrés', 'apellido', 'Torres', 'direccion', 'Calle 25, Cali', 'correo', 'andres@logitrack.com', 'rol', 'EMPLEADO', 'estado', 'PENDIENTE', 'fechaRegistro', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'bodegaId', NULL, 'nombreBodega', NULL), JSON_OBJECT('id', @empleado_3, 'nombre', 'Andrés', 'apellido', 'Torres', 'direccion', 'Calle 25, Cali', 'correo', 'andres@logitrack.com', 'rol', 'EMPLEADO', 'estado', 'ACTIVO', 'fechaRegistro', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'bodegaId', 3, 'nombreBodega', 'Bodega Cali'));
UPDATE bodega SET encargado_id = @empleado_3 WHERE id = 3;
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
    ('UPDATE', @fecha_datos, @admin_id, 'Bodega', 3, JSON_OBJECT('id', 3, 'nombre', 'Bodega Cali', 'direccion', 'Calle 25 # 40-18', 'capacidad', 450, 'ciudadId', 3, 'nombreCiudad', 'Cali', 'nombreDepartamento', 'Valle del Cauca', 'encargadoId', NULL, 'nombreEncargado', NULL), JSON_OBJECT('id', 3, 'nombre', 'Bodega Cali', 'direccion', 'Calle 25 # 40-18', 'capacidad', 450, 'ciudadId', 3, 'nombreCiudad', 'Cali', 'nombreDepartamento', 'Valle del Cauca', 'encargadoId', @empleado_3, 'nombreEncargado', 'Andrés Torres'));

-- 6. Movimientos, inventario y auditorias simuladas
-- El inventario parte de cero y se actualiza con cada movimiento.
-- Las transferencias descuentan en el origen y suman en el destino.

-- Movimiento 1: ENTRADA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (1, 'ENTRADA', @fecha_datos, @empleado_1, NULL, 1, 'Recepción inicial de tecnología');
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (1, 1, 1, 80, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (1, 1, 1, 80);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (2, 2, 1, 45, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (2, 1, 2, 45);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (3, 3, 1, 60, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (3, 1, 3, 60);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (4, 7, 1, 30, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (4, 1, 7, 30);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Inventario', 1, NULL, JSON_OBJECT('id', 1, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 80, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 1, NULL, JSON_OBJECT('id', 1, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'cantidad', 80)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Inventario', 2, NULL, JSON_OBJECT('id', 2, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 45, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 2, NULL, JSON_OBJECT('id', 2, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 45)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Inventario', 3, NULL, JSON_OBJECT('id', 3, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 60, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 3, NULL, JSON_OBJECT('id', 3, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'cantidad', 60)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Inventario', 4, NULL, JSON_OBJECT('id', 4, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 30, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 4, NULL, JSON_OBJECT('id', 4, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'cantidad', 30)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Movimiento', 1, NULL, JSON_OBJECT('id', 1, 'tipo', 'ENTRADA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_1, 'nombreUsuario', 'Carlos Ramirez', 'bodegaOrigenId', NULL, 'nombreBodegaOrigen', NULL, 'bodegaDestinoId', 1, 'nombreBodegaDestino', 'Bodega Norte', 'observacion', 'Recepción inicial de tecnología', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 1, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'cantidad', 80), JSON_OBJECT('id', 2, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 45), JSON_OBJECT('id', 3, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'cantidad', 60), JSON_OBJECT('id', 4, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'cantidad', 30))));

-- Movimiento 2: ENTRADA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (2, 'ENTRADA', @fecha_datos, @empleado_2, NULL, 2, 'Recepción de equipos y mobiliario');
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (5, 1, 2, 60, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (5, 2, 1, 60);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (6, 4, 2, 18, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (6, 2, 4, 18);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (7, 6, 2, 24, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (7, 2, 6, 24);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (8, 5, 2, 12, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (8, 2, 5, 12);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (9, 8, 2, 40, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (9, 2, 8, 40);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Inventario', 5, NULL, JSON_OBJECT('id', 5, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 60, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 5, NULL, JSON_OBJECT('id', 5, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'cantidad', 60)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Inventario', 6, NULL, JSON_OBJECT('id', 6, 'productoId', 4, 'nombreProducto', 'Impresora HP', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 18, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 6, NULL, JSON_OBJECT('id', 6, 'productoId', 4, 'nombreProducto', 'Impresora HP', 'cantidad', 18)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Inventario', 7, NULL, JSON_OBJECT('id', 7, 'productoId', 6, 'nombreProducto', 'Silla ergonómica', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 24, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 7, NULL, JSON_OBJECT('id', 7, 'productoId', 6, 'nombreProducto', 'Silla ergonómica', 'cantidad', 24)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Inventario', 8, NULL, JSON_OBJECT('id', 8, 'productoId', 5, 'nombreProducto', 'Escritorio', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 12, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 8, NULL, JSON_OBJECT('id', 8, 'productoId', 5, 'nombreProducto', 'Escritorio', 'cantidad', 12)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Inventario', 9, NULL, JSON_OBJECT('id', 9, 'productoId', 8, 'nombreProducto', 'Extensión eléctrica', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 40, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 9, NULL, JSON_OBJECT('id', 9, 'productoId', 8, 'nombreProducto', 'Extensión eléctrica', 'cantidad', 40)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Movimiento', 2, NULL, JSON_OBJECT('id', 2, 'tipo', 'ENTRADA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_2, 'nombreUsuario', 'Laura Gómez', 'bodegaOrigenId', NULL, 'nombreBodegaOrigen', NULL, 'bodegaDestinoId', 2, 'nombreBodegaDestino', 'Bodega Central', 'observacion', 'Recepción de equipos y mobiliario', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 5, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'cantidad', 60), JSON_OBJECT('id', 6, 'productoId', 4, 'nombreProducto', 'Impresora HP', 'cantidad', 18), JSON_OBJECT('id', 7, 'productoId', 6, 'nombreProducto', 'Silla ergonómica', 'cantidad', 24), JSON_OBJECT('id', 8, 'productoId', 5, 'nombreProducto', 'Escritorio', 'cantidad', 12), JSON_OBJECT('id', 9, 'productoId', 8, 'nombreProducto', 'Extensión eléctrica', 'cantidad', 40))));

-- Movimiento 3: ENTRADA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (3, 'ENTRADA', @fecha_datos, @empleado_3, NULL, 3, 'Recepción de mercancía en Cali');
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (10, 3, 3, 30, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (10, 3, 3, 30);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (11, 9, 3, 25, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (11, 3, 9, 25);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (12, 2, 3, 20, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (12, 3, 2, 20);
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (13, 7, 3, 18, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (13, 3, 7, 18);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'Inventario', 10, NULL, JSON_OBJECT('id', 10, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 30, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'DetalleMovimiento', 10, NULL, JSON_OBJECT('id', 10, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'cantidad', 30)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'Inventario', 11, NULL, JSON_OBJECT('id', 11, 'productoId', 9, 'nombreProducto', 'Cafetera', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 25, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'DetalleMovimiento', 11, NULL, JSON_OBJECT('id', 11, 'productoId', 9, 'nombreProducto', 'Cafetera', 'cantidad', 25)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'Inventario', 12, NULL, JSON_OBJECT('id', 12, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 20, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'DetalleMovimiento', 12, NULL, JSON_OBJECT('id', 12, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 20)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'Inventario', 13, NULL, JSON_OBJECT('id', 13, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 18, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'DetalleMovimiento', 13, NULL, JSON_OBJECT('id', 13, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'cantidad', 18)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'Movimiento', 3, NULL, JSON_OBJECT('id', 3, 'tipo', 'ENTRADA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_3, 'nombreUsuario', 'Andrés Torres', 'bodegaOrigenId', NULL, 'nombreBodegaOrigen', NULL, 'bodegaDestinoId', 3, 'nombreBodegaDestino', 'Bodega Cali', 'observacion', 'Recepción de mercancía en Cali', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 10, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'cantidad', 30), JSON_OBJECT('id', 11, 'productoId', 9, 'nombreProducto', 'Cafetera', 'cantidad', 25), JSON_OBJECT('id', 12, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 20), JSON_OBJECT('id', 13, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'cantidad', 18))));

-- Movimiento 4: SALIDA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (4, 'SALIDA', @fecha_datos, @empleado_1, 1, NULL, 'Despacho de equipos');
UPDATE inventario SET cantidad = 68, fecha_actualizacion = @fecha_datos WHERE id = 1;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (14, 4, 1, 12);
UPDATE inventario SET cantidad = 37, fecha_actualizacion = @fecha_datos WHERE id = 2;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (15, 4, 2, 8);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_1, 'Inventario', 1, JSON_OBJECT('id', 1, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 80, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 1, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 68, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 14, NULL, JSON_OBJECT('id', 14, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'cantidad', 12)),
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_1, 'Inventario', 2, JSON_OBJECT('id', 2, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 45, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 2, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 37, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 15, NULL, JSON_OBJECT('id', 15, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 8)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Movimiento', 4, NULL, JSON_OBJECT('id', 4, 'tipo', 'SALIDA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_1, 'nombreUsuario', 'Carlos Ramirez', 'bodegaOrigenId', 1, 'nombreBodegaOrigen', 'Bodega Norte', 'bodegaDestinoId', NULL, 'nombreBodegaDestino', NULL, 'observacion', 'Despacho de equipos', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 14, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'cantidad', 12), JSON_OBJECT('id', 15, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 8))));

-- Movimiento 5: SALIDA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (5, 'SALIDA', @fecha_datos, @empleado_2, 2, NULL, 'Entrega de impresoras y sillas');
UPDATE inventario SET cantidad = 7, fecha_actualizacion = @fecha_datos WHERE id = 6;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (16, 5, 4, 11);
UPDATE inventario SET cantidad = 18, fecha_actualizacion = @fecha_datos WHERE id = 7;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (17, 5, 6, 6);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_2, 'Inventario', 6, JSON_OBJECT('id', 6, 'productoId', 4, 'nombreProducto', 'Impresora HP', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 18, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 6, 'productoId', 4, 'nombreProducto', 'Impresora HP', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 7, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 16, NULL, JSON_OBJECT('id', 16, 'productoId', 4, 'nombreProducto', 'Impresora HP', 'cantidad', 11)),
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_2, 'Inventario', 7, JSON_OBJECT('id', 7, 'productoId', 6, 'nombreProducto', 'Silla ergonómica', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 24, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 7, 'productoId', 6, 'nombreProducto', 'Silla ergonómica', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 18, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 17, NULL, JSON_OBJECT('id', 17, 'productoId', 6, 'nombreProducto', 'Silla ergonómica', 'cantidad', 6)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Movimiento', 5, NULL, JSON_OBJECT('id', 5, 'tipo', 'SALIDA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_2, 'nombreUsuario', 'Laura Gómez', 'bodegaOrigenId', 2, 'nombreBodegaOrigen', 'Bodega Central', 'bodegaDestinoId', NULL, 'nombreBodegaDestino', NULL, 'observacion', 'Entrega de impresoras y sillas', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 16, 'productoId', 4, 'nombreProducto', 'Impresora HP', 'cantidad', 11), JSON_OBJECT('id', 17, 'productoId', 6, 'nombreProducto', 'Silla ergonómica', 'cantidad', 6))));

-- Movimiento 6: SALIDA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (6, 'SALIDA', @fecha_datos, @empleado_3, 3, NULL, 'Despacho de cafeteras');
UPDATE inventario SET cantidad = 6, fecha_actualizacion = @fecha_datos WHERE id = 11;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (18, 6, 9, 19);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_3, 'Inventario', 11, JSON_OBJECT('id', 11, 'productoId', 9, 'nombreProducto', 'Cafetera', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 25, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 11, 'productoId', 9, 'nombreProducto', 'Cafetera', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 6, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'DetalleMovimiento', 18, NULL, JSON_OBJECT('id', 18, 'productoId', 9, 'nombreProducto', 'Cafetera', 'cantidad', 19)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'Movimiento', 6, NULL, JSON_OBJECT('id', 6, 'tipo', 'SALIDA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_3, 'nombreUsuario', 'Andrés Torres', 'bodegaOrigenId', 3, 'nombreBodegaOrigen', 'Bodega Cali', 'bodegaDestinoId', NULL, 'nombreBodegaDestino', NULL, 'observacion', 'Despacho de cafeteras', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 18, 'productoId', 9, 'nombreProducto', 'Cafetera', 'cantidad', 19))));

-- Movimiento 7: TRANSFERENCIA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (7, 'TRANSFERENCIA', @fecha_datos, @empleado_1, 1, 2, 'Reposición de monitores y cables en Bogotá');
UPDATE inventario SET cantidad = 53, fecha_actualizacion = @fecha_datos WHERE id = 1;
UPDATE inventario SET cantidad = 75, fecha_actualizacion = @fecha_datos WHERE id = 5;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (19, 7, 1, 15);
UPDATE inventario SET cantidad = 20, fecha_actualizacion = @fecha_datos WHERE id = 4;
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (14, 7, 2, 10, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (20, 7, 7, 10);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_1, 'Inventario', 1, JSON_OBJECT('id', 1, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 68, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 1, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 53, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_1, 'Inventario', 5, JSON_OBJECT('id', 5, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 60, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 5, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 75, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 19, NULL, JSON_OBJECT('id', 19, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'cantidad', 15)),
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_1, 'Inventario', 4, JSON_OBJECT('id', 4, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 30, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 4, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 20, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Inventario', 14, NULL, JSON_OBJECT('id', 14, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 10, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 20, NULL, JSON_OBJECT('id', 20, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'cantidad', 10)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Movimiento', 7, NULL, JSON_OBJECT('id', 7, 'tipo', 'TRANSFERENCIA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_1, 'nombreUsuario', 'Carlos Ramirez', 'bodegaOrigenId', 1, 'nombreBodegaOrigen', 'Bodega Norte', 'bodegaDestinoId', 2, 'nombreBodegaDestino', 'Bodega Central', 'observacion', 'Reposición de monitores y cables en Bogotá', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 19, 'productoId', 1, 'nombreProducto', 'Monitor Samsung', 'cantidad', 15), JSON_OBJECT('id', 20, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'cantidad', 10))));

-- Movimiento 8: TRANSFERENCIA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (8, 'TRANSFERENCIA', @fecha_datos, @empleado_2, 2, 3, 'Traslado de mobiliario y accesorios a Cali');
UPDATE inventario SET cantidad = 6, fecha_actualizacion = @fecha_datos WHERE id = 8;
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (15, 5, 3, 6, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (21, 8, 5, 6);
UPDATE inventario SET cantidad = 28, fecha_actualizacion = @fecha_datos WHERE id = 9;
INSERT INTO inventario (id, producto_id, bodega_id, cantidad, fecha_actualizacion) VALUES
    (16, 8, 3, 12, @fecha_datos);
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (22, 8, 8, 12);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_2, 'Inventario', 8, JSON_OBJECT('id', 8, 'productoId', 5, 'nombreProducto', 'Escritorio', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 12, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 8, 'productoId', 5, 'nombreProducto', 'Escritorio', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 6, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Inventario', 15, NULL, JSON_OBJECT('id', 15, 'productoId', 5, 'nombreProducto', 'Escritorio', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 6, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 21, NULL, JSON_OBJECT('id', 21, 'productoId', 5, 'nombreProducto', 'Escritorio', 'cantidad', 6)),
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_2, 'Inventario', 9, JSON_OBJECT('id', 9, 'productoId', 8, 'nombreProducto', 'Extensión eléctrica', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 40, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 9, 'productoId', 8, 'nombreProducto', 'Extensión eléctrica', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 28, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Inventario', 16, NULL, JSON_OBJECT('id', 16, 'productoId', 8, 'nombreProducto', 'Extensión eléctrica', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 12, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 22, NULL, JSON_OBJECT('id', 22, 'productoId', 8, 'nombreProducto', 'Extensión eléctrica', 'cantidad', 12)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Movimiento', 8, NULL, JSON_OBJECT('id', 8, 'tipo', 'TRANSFERENCIA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_2, 'nombreUsuario', 'Laura Gómez', 'bodegaOrigenId', 2, 'nombreBodegaOrigen', 'Bodega Central', 'bodegaDestinoId', 3, 'nombreBodegaDestino', 'Bodega Cali', 'observacion', 'Traslado de mobiliario y accesorios a Cali', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 21, 'productoId', 5, 'nombreProducto', 'Escritorio', 'cantidad', 6), JSON_OBJECT('id', 22, 'productoId', 8, 'nombreProducto', 'Extensión eléctrica', 'cantidad', 12))));

-- Movimiento 9: TRANSFERENCIA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (9, 'TRANSFERENCIA', @fecha_datos, @empleado_3, 3, 1, 'Reposición de periféricos en Medellín');
UPDATE inventario SET cantidad = 20, fecha_actualizacion = @fecha_datos WHERE id = 10;
UPDATE inventario SET cantidad = 70, fecha_actualizacion = @fecha_datos WHERE id = 3;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (23, 9, 3, 10);
UPDATE inventario SET cantidad = 15, fecha_actualizacion = @fecha_datos WHERE id = 12;
UPDATE inventario SET cantidad = 42, fecha_actualizacion = @fecha_datos WHERE id = 2;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (24, 9, 2, 5);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_3, 'Inventario', 10, JSON_OBJECT('id', 10, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 30, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 10, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 20, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_3, 'Inventario', 3, JSON_OBJECT('id', 3, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 60, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 3, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 70, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'DetalleMovimiento', 23, NULL, JSON_OBJECT('id', 23, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'cantidad', 10)),
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_3, 'Inventario', 12, JSON_OBJECT('id', 12, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 20, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 12, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 15, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_3, 'Inventario', 2, JSON_OBJECT('id', 2, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 37, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 2, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 42, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'DetalleMovimiento', 24, NULL, JSON_OBJECT('id', 24, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 5)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'Movimiento', 9, NULL, JSON_OBJECT('id', 9, 'tipo', 'TRANSFERENCIA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_3, 'nombreUsuario', 'Andrés Torres', 'bodegaOrigenId', 3, 'nombreBodegaOrigen', 'Bodega Cali', 'bodegaDestinoId', 1, 'nombreBodegaDestino', 'Bodega Norte', 'observacion', 'Reposición de periféricos en Medellín', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 23, 'productoId', 3, 'nombreProducto', 'Mouse inalámbrico', 'cantidad', 10), JSON_OBJECT('id', 24, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 5))));

-- Movimiento 10: SALIDA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (10, 'SALIDA', @fecha_datos, @empleado_1, 1, NULL, 'Despacho de cables HDMI');
UPDATE inventario SET cantidad = 2, fecha_actualizacion = @fecha_datos WHERE id = 4;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (25, 10, 7, 18);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_1, 'Inventario', 4, JSON_OBJECT('id', 4, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 20, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 4, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'bodegaId', 1, 'nombreBodega', 'Bodega Norte', 'cantidad', 2, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'DetalleMovimiento', 25, NULL, JSON_OBJECT('id', 25, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'cantidad', 18)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_1, 'Movimiento', 10, NULL, JSON_OBJECT('id', 10, 'tipo', 'SALIDA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_1, 'nombreUsuario', 'Carlos Ramirez', 'bodegaOrigenId', 1, 'nombreBodegaOrigen', 'Bodega Norte', 'bodegaDestinoId', NULL, 'nombreBodegaDestino', NULL, 'observacion', 'Despacho de cables HDMI', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 25, 'productoId', 7, 'nombreProducto', 'Cable HDMI', 'cantidad', 18))));

-- Movimiento 11: SALIDA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (11, 'SALIDA', @fecha_datos, @empleado_2, 2, NULL, 'Entrega de escritorios restantes');
UPDATE inventario SET cantidad = 0, fecha_actualizacion = @fecha_datos WHERE id = 8;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (26, 11, 5, 6);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_2, 'Inventario', 8, JSON_OBJECT('id', 8, 'productoId', 5, 'nombreProducto', 'Escritorio', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 6, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 8, 'productoId', 5, 'nombreProducto', 'Escritorio', 'bodegaId', 2, 'nombreBodega', 'Bodega Central', 'cantidad', 0, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'DetalleMovimiento', 26, NULL, JSON_OBJECT('id', 26, 'productoId', 5, 'nombreProducto', 'Escritorio', 'cantidad', 6)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_2, 'Movimiento', 11, NULL, JSON_OBJECT('id', 11, 'tipo', 'SALIDA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_2, 'nombreUsuario', 'Laura Gómez', 'bodegaOrigenId', 2, 'nombreBodegaOrigen', 'Bodega Central', 'bodegaDestinoId', NULL, 'nombreBodegaDestino', NULL, 'observacion', 'Entrega de escritorios restantes', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 26, 'productoId', 5, 'nombreProducto', 'Escritorio', 'cantidad', 6))));

-- Movimiento 12: SALIDA
INSERT INTO movimiento (id, tipo, fecha, usuario_id, bodega_origen_id, bodega_destino_id, observacion) VALUES
    (12, 'SALIDA', @fecha_datos, @empleado_3, 3, NULL, 'Despacho de teclados');
UPDATE inventario SET cantidad = 7, fecha_actualizacion = @fecha_datos WHERE id = 12;
INSERT INTO detalle_movimiento (id, movimiento_id, producto_id, cantidad) VALUES
    (27, 12, 2, 8);
INSERT INTO auditoria (tipo_operacion, fecha, usuario_id, entidad_afectada, registro_afectado_id, valores_anteriores, valores_nuevos) VALUES
                                                                                                                                          ('UPDATE', @fecha_datos, @empleado_3, 'Inventario', 12, JSON_OBJECT('id', 12, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 15, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s')), JSON_OBJECT('id', 12, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'bodegaId', 3, 'nombreBodega', 'Bodega Cali', 'cantidad', 7, 'fechaActualizacion', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'))),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'DetalleMovimiento', 27, NULL, JSON_OBJECT('id', 27, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 8)),
                                                                                                                                          ('INSERT', @fecha_datos, @empleado_3, 'Movimiento', 12, NULL, JSON_OBJECT('id', 12, 'tipo', 'SALIDA', 'fecha', DATE_FORMAT(@fecha_datos, '%Y-%m-%dT%H:%i:%s'), 'usuarioId', @empleado_3, 'nombreUsuario', 'Andrés Torres', 'bodegaOrigenId', 3, 'nombreBodegaOrigen', 'Bodega Cali', 'bodegaDestinoId', NULL, 'nombreBodegaDestino', NULL, 'observacion', 'Despacho de teclados', 'detalles', JSON_ARRAY(JSON_OBJECT('id', 27, 'productoId', 2, 'nombreProducto', 'Teclado Logitech', 'cantidad', 8))));

COMMIT;

-- 7. Consultas de verificacion (solo lectura)
SELECT id, nombre, apellido, correo, rol, estado FROM usuario;
SELECT b.nombre AS bodega, b.capacidad, COALESCE(SUM(i.cantidad), 0) AS unidades_almacenadas,
       b.capacidad - COALESCE(SUM(i.cantidad), 0) AS capacidad_disponible
FROM bodega b LEFT JOIN inventario i ON i.bodega_id = b.id
GROUP BY b.id, b.nombre, b.capacidad ORDER BY b.id;
SELECT COUNT(*) AS movimientos FROM movimiento;
SELECT COUNT(*) AS auditorias FROM auditoria;
