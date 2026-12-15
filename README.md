# LogiTrack — Sistema de gestión de bodegas e inventarios

**LogiTrack** es una aplicación desarrollada con Java y Spring Boot que permite administrar de manera centralizada las bodegas, productos, existencias y movimientos de inventario de una empresa con presencia en distintas ciudades.

El proyecto busca facilitar el control de los recursos almacenados, mantener la trazabilidad de los movimientos y proporcionar información sobre el estado del inventario en cada bodega. Para ello, implementa una API REST, una base de datos relacional MySQL y un sistema de autenticación y autorización mediante JWT, complementado con una interfaz web.

## 1. Tecnologías utilizadas

| Tecnología | Uso en LogiTrack |
|---|---|
| **Java 21** | Desarrollo del backend y de la lógica de negocio. |
| **Spring Boot** | Configuración y desarrollo de la aplicación backend. |
| **Spring Web MVC** | Implementación de controladores y endpoints REST. |
| **Spring Data JPA** | Acceso y persistencia de datos mediante repositorios. |
| **Hibernate** | Mapeo objeto-relacional (ORM) entre las entidades Java y MySQL. |
| **MySQL** | Almacenamiento relacional de usuarios, bodegas, productos, inventarios, movimientos y auditorías. |
| **Spring Security** | Autenticación, autorización y protección de endpoints. |
| **JWT (JSON Web Token)** | Autenticación mediante tokens y acceso a recursos protegidos. |
| **BCrypt** | Protección de las contraseñas mediante hashing. |
| **Jakarta Bean Validation** | Validación de los datos recibidos por la API. |
| **Lombok** | Reducción de código repetitivo en las clases Java. |
| **Swagger / OpenAPI 3** | Documentación interactiva y pruebas de los endpoints REST. |
| **Apache Maven** | Gestión de dependencias y compilación del proyecto. |
| **Apache Tomcat** | Servidor web embebido en Spring Boot. |
| **IntelliJ IDEA** | Entorno de desarrollo del backend. |
| **MySQL Workbench** | Administración de la base de datos y ejecución de scripts SQL. |
| **HTML, CSS y JavaScript** | Desarrollo de la interfaz web que consume la API REST. |

## 2. Funcionalidades

### Funcionalidades generales

- Gestión de departamentos y ciudades.
- Gestión de bodegas distribuidas en distintas ubicaciones geográficas.
- Gestión de categorías y productos.
- Registro de usuarios y aprobación de solicitudes de acceso.
- Autenticación mediante correo electrónico y contraseña.
- Autorización de operaciones según el rol del usuario.
- Asignación de empleados y encargados a las bodegas.
- Consulta de inventarios por producto y bodega.
- Registro de entradas, salidas y transferencias de productos.
- Control de existencias y capacidad de almacenamiento.
- Consulta del historial de movimientos.
- Identificación de productos con stock inferior a 10 unidades.
- Generación de reportes de inventario y productos más movilizados.
- Registro de auditorías y consulta de cambios realizados sobre la información.
- Documentación interactiva de la API mediante Swagger.

### Funcionalidades por rol

| Rol | Operaciones disponibles |
|---|---|
| **ADMIN** | Gestionar departamentos, ciudades, bodegas, categorías, productos y usuarios; aprobar o rechazar solicitudes de registro; asignar empleados y encargados; consultar inventarios globales, movimientos, reportes y auditorías. |
| **EMPLEADO** | Consultar los productos y categorías disponibles, visualizar su bodega e inventario asignado, registrar entradas, salidas y transferencias, y consultar su historial de movimientos asociado a la bodega. |

El administrador cuenta con una visión global de las operaciones de la empresa, mientras que los empleados únicamente pueden realizar operaciones de inventario en la bodega que tienen asignada.

## 3. Flujo y reglas de negocio

### Ciclo de gestión de usuarios

1. **Registro:** el usuario completa el formulario de registro con sus datos personales, correo electrónico y contraseña.
2. **Solicitud pendiente:** el sistema registra al usuario con rol `EMPLEADO` y estado `PENDIENTE`.
3. **Evaluación:** el administrador consulta las solicitudes pendientes y decide aprobarlas o rechazarlas.
4. **Asignación:** al aprobar una solicitud, el administrador asigna al empleado una bodega y cambia su estado a `ACTIVO`.
5. **Autenticación:** el empleado puede iniciar sesión y obtener un token JWT para acceder a las funcionalidades autorizadas.
6. **Operación:** el empleado realiza movimientos de inventario en su bodega asignada.
7. **Desactivación:** el administrador puede desactivar una cuenta, conservando el historial de operaciones realizadas por el usuario.

### Ciclo de los movimientos de inventario

| Tipo de movimiento | Descripción | Efecto sobre el inventario |
|---|---|---|
| **ENTRADA** | Recepción de productos en una bodega. | Incrementa las existencias de la bodega de destino. |
| **SALIDA** | Retiro de productos de una bodega. | Disminuye las existencias de la bodega de origen. |
| **TRANSFERENCIA** | Traslado de productos entre dos bodegas diferentes. | Disminuye las existencias en el origen e incrementa las existencias en el destino. |

Un movimiento puede incluir uno o varios productos. Cada producto y su cantidad se almacenan como un detalle asociado al movimiento correspondiente.

### Principales reglas de negocio

- **Asignación de empleados:** cada empleado puede estar asignado como máximo a una bodega. Una bodega puede tener varios empleados.
- **Encargados:** el encargado de una bodega debe ser un empleado activo asignado a esa misma bodega.
- **Control de acceso:** únicamente los usuarios activos pueden iniciar sesión y acceder a los recursos protegidos.
- **Separación de responsabilidades:** el administrador gestiona los recursos y supervisa las operaciones, mientras que los empleados registran los movimientos de inventario.
- **Control de existencias:** no se permiten salidas ni transferencias que superen la cantidad disponible de un producto.
- **Control de capacidad:** las entradas y transferencias no pueden provocar que una bodega supere su capacidad máxima de almacenamiento.
- **Cantidades positivas:** los detalles de los movimientos deben contener cantidades superiores a cero.
- **Transferencias:** la bodega de origen y la bodega de destino deben ser diferentes.
- **Stock bajo:** se identifican los registros de inventario cuya cantidad disponible es inferior a 10 unidades.
- **Integridad referencial:** no se permite eliminar productos, bodegas u otros registros cuando existen referencias que requieren conservar su información.
- **Conservación del historial:** la desactivación de un empleado no elimina los movimientos ni las auditorías asociados a su cuenta.
- **Actualización de existencias:** el inventario se modifica mediante los movimientos registrados, manteniendo la relación entre las operaciones y las cantidades almacenadas.
- **Integridad transaccional:** las operaciones críticas se ejecutan mediante transacciones para evitar actualizaciones parciales o inconsistencias.
- **Auditoría:** las operaciones auditadas registran el usuario responsable, la fecha, el tipo de operación, la entidad afectada y los valores anteriores o nuevos, según corresponda.

## 4. Arquitectura y estructura del proyecto

LogiTrack implementa una arquitectura por capas basada en Spring Boot, utilizando controladores REST, servicios, repositorios, entidades, DTO y mappers.

Esta organización permite separar las responsabilidades de cada componente, facilitar el mantenimiento del código y evitar que los controladores interactúen directamente con la base de datos.

### Flujo general de la aplicación

```text
Frontend (HTML, CSS y JavaScript)
                │
                │ Peticiones HTTP / JSON
                ▼
        Spring Security / JWT
                │
                ▼
           Controller
                │
                ▼
             Service
                │
                ▼
           Repository
                │
                ▼
        JPA / Hibernate
                │
                ▼
              MySQL
```

### Responsabilidad de los paquetes

| Paquete | Responsabilidad |
|---|---|
| `model` | Entidades que representan las tablas y relaciones de la base de datos. |
| `dto` | Objetos utilizados para recibir y devolver información a través de la API. |
| `mapper` | Conversión entre entidades y DTO. |
| `repository` | Acceso a datos mediante Spring Data JPA y consultas personalizadas. |
| `service` | Definición de operaciones y aplicación de las reglas de negocio. |
| `controller` | Exposición de endpoints REST y recepción de solicitudes HTTP. |
| `exception` | Manejo centralizado de excepciones y respuestas de error. |
| `config` | Configuración de seguridad, JWT, CORS e inicialización de la aplicación. |

### Árbol de directorios

```text
logitrack/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/logitrack/logitrack/
│       │       ├── config/
│       │       ├── controller/
│       │       ├── dto/
│       │       ├── exception/
│       │       ├── mapper/
│       │       ├── model/
│       │       ├── repository/
│       │       └── service/
│       └── resources/
│           ├── application.properties
│           ├── schema.sql
│           └── data.sql
├── pruebas/
│   └── ...
├── pom.xml
├── .gitignore
└── README.md
```

> La carpeta `pruebas/` contiene las capturas de funcionamiento de la aplicación. El frontend se distribuye de manera independiente al repositorio del backend. Se omiten los archivos y directorios generados automáticamente durante la compilación.

### Modelo de base de datos

La base de datos de LogiTrack se encuentra organizada en 11 tablas relacionadas mediante claves primarias y foráneas.

| Tabla | Responsabilidad |
|---|---|
| `departamento` | Almacenar las divisiones territoriales. |
| `ciudad` | Almacenar las ciudades asociadas a los departamentos. |
| `usuario` | Almacenar los datos, credenciales, roles y estados de los usuarios. |
| `bodega` | Representar las instalaciones de almacenamiento de la empresa. |
| `usuario_bodega` | Registrar las asignaciones de empleados a las bodegas. |
| `categoria` | Clasificar los productos. |
| `producto` | Almacenar la información del catálogo de productos. |
| `inventario` | Registrar las existencias de cada producto en cada bodega. |
| `movimiento` | Almacenar las entradas, salidas y transferencias. |
| `detalle_movimiento` | Registrar los productos y cantidades de cada movimiento. |
| `auditoria` | Almacenar el historial de operaciones auditadas. |

La tabla `inventario` permite representar la relación entre productos y bodegas, de manera que un mismo producto pueda encontrarse almacenado en distintas ubicaciones con cantidades independientes.

Asimismo, la separación entre `movimiento` y `detalle_movimiento` permite registrar operaciones que involucran múltiples productos.

## 5. Conceptos y principios de desarrollo

- **Programación orientada a objetos:** utilización de encapsulamiento, abstracción y composición en la construcción de las entidades y componentes del sistema.

- **Principios SOLID:** aplicación de criterios de separación de responsabilidades y dependencia de abstracciones mediante la división entre controladores, servicios, repositorios y mappers.

- **Arquitectura por capas:** organización de los componentes según sus responsabilidades, facilitando el mantenimiento y la extensión del sistema.

- **Inyección de dependencias:** utilización del contenedor de Spring para administrar los componentes y sus dependencias.

- **API REST:** comunicación entre el frontend y el backend mediante solicitudes HTTP y representaciones JSON.

- **DTO (Data Transfer Object):** separación de las entidades persistentes respecto de los datos recibidos y enviados mediante la API.

- **ORM (Object-Relational Mapping):** utilización de JPA e Hibernate para representar las tablas y relaciones de MySQL mediante objetos Java.

- **Spring Data JPA:** implementación de repositorios para las operaciones de persistencia, consultas derivadas y consultas personalizadas.

- **Transacciones:** utilización de `@Transactional` en operaciones que requieren mantener la consistencia de la información.

- **Validación de datos:** utilización de Jakarta Bean Validation y validaciones de negocio en la capa de servicios.

- **Manejo centralizado de excepciones:** generación de respuestas de error consistentes ante solicitudes inválidas y operaciones no permitidas.

- **Seguridad:** autenticación mediante JWT, autorización según roles y almacenamiento de contraseñas mediante BCrypt.

- **Auditoría:** registro de operaciones desde la capa de servicios, conservando información sobre los cambios realizados.

- **Precisión monetaria:** utilización de `BigDecimal` para representar los precios de los productos.

## 6. Instalación y configuración

### Requisitos previos

- **JDK 21**.
- **MySQL Server 8.0.16 o superior**.
- **Apache Maven**.
- **IntelliJ IDEA** o un entorno compatible con Java y Maven.
- **MySQL Workbench** para ejecutar los scripts SQL.
- **Git** para clonar el repositorio.
- Un navegador web para acceder a Swagger y al frontend.
- Un servidor web local, como Live Server, para ejecutar el frontend.

Las dependencias necesarias para el backend se encuentran declaradas en el archivo `pom.xml` y pueden descargarse mediante Maven.

### Paso 1. Clonar el repositorio

```bash
git clone URL_DEL_REPOSITORIO
cd NOMBRE_DEL_REPOSITORIO
```

Abre la carpeta del proyecto desde IntelliJ IDEA y permite que Maven resuelva las dependencias.

### Paso 2. Crear la base de datos y las tablas

1. Inicia MySQL Server.
2. Abre MySQL Workbench.
3. Abre el archivo [`schema.sql`](src/main/resources/schema.sql).
4. Ejecuta todo su contenido.

El script crea la base de datos `logitrack`, las tablas, relaciones y restricciones necesarias para el funcionamiento de la aplicación.

### Paso 3. Configurar la conexión con MySQL

El archivo [`application.properties`](src/main/resources/application.properties) contiene la configuración de conexión con la base de datos.

La configuración local utiliza los siguientes parámetros:

| Parámetro | Valor |
|---|---|
| Servidor | `localhost` |
| Puerto de MySQL | `3306` |
| Base de datos | `logitrack` |
| Usuario de MySQL | `root` |
| Puerto del backend | `8080` |

En caso de utilizar una configuración diferente de MySQL, se deben ajustar los parámetros correspondientes.

### Paso 4. Configurar las variables de entorno

Para evitar almacenar credenciales directamente en el código fuente, LogiTrack utiliza variables de entorno.

| Variable | Descripción |
|---|---|
| `DB_PASSWORD` | Contraseña del usuario de MySQL. |
| `JWT_SECRET` | Clave secreta utilizada para firmar y validar los tokens JWT. |
| `ADMIN_EMAIL` | Correo electrónico del administrador inicial. |
| `ADMIN_PASSWORD` | Contraseña del administrador inicial. |

En IntelliJ IDEA, estas variables pueden configurarse desde:

**Run > Edit Configurations > Environment variables**

La contraseña del administrador inicial debe contener como mínimo 12 caracteres y no superar el límite de 72 bytes de BCrypt. La clave JWT debe ser compatible con el algoritmo de firma utilizado por la aplicación.

> Las credenciales privadas y las claves secretas no deben publicarse en el repositorio.

### Paso 5. Crear el administrador inicial

Ejecuta la aplicación Spring Boot por primera vez.

La clase `AdminInitializer` comprueba si existe un usuario con rol `ADMIN`. En caso contrario, crea automáticamente el administrador inicial utilizando las variables de entorno `ADMIN_EMAIL` y `ADMIN_PASSWORD`.

El administrador se crea con las siguientes características:

- Rol: `ADMIN`.
- Estado: `ACTIVO`.
- Contraseña protegida mediante BCrypt.
- Sin bodega asignada.

Si ya existe un administrador, la aplicación no crea otro ni modifica sus credenciales.

### Paso 6. Cargar los datos de prueba

1. Detén temporalmente la aplicación Spring Boot.
2. Abre el archivo [`data.sql`](src/main/resources/data.sql) en MySQL Workbench.
3. Comprueba que la base de datos únicamente contenga el administrador inicial.
4. Ejecuta el contenido del script una sola vez.
5. Comprueba que los registros se hayan insertado correctamente.

El script proporciona datos de demostración correspondientes a departamentos, ciudades, bodegas, categorías, productos, empleados, inventarios, movimientos y auditorías.

La configuración del proyecto utiliza:

```properties
spring.jpa.hibernate.ddl-auto=validate
spring.sql.init.mode=never
```

Por lo tanto, la creación del esquema y la carga de datos de prueba se realizan manualmente mediante los scripts SQL.

## 7. Ejecución y usuarios de prueba

### Ejecución del backend

Ejecuta la aplicación desde IntelliJ IDEA mediante la clase principal de Spring Boot.

También es posible iniciar el proyecto desde una terminal, después de configurar las variables de entorno necesarias:

```bash
mvn spring-boot:run
```

El backend estará disponible en:

**http://localhost:8080**

### Ejecución del frontend

La interfaz web de LogiTrack se entrega de manera independiente al repositorio del backend.

Para utilizarla:

1. Comprueba que MySQL Server esté en ejecución.
2. Inicia el backend de Spring Boot.
3. Abre la carpeta del frontend en Visual Studio Code.
4. Ejecuta `index.html` mediante la extensión Live Server.
5. Accede a la aplicación desde el navegador.

La configuración local del frontend utiliza la siguiente dirección para consumir la API:

```text
http://localhost:8080
```

El backend permite las peticiones desde los orígenes locales configurados para el frontend mediante CORS, incluyendo el puerto `5500`.

### Cuentas de prueba

| Usuario | Correo electrónico | Contraseña | Rol | Estado | Bodega |
|---|---|---|---|---|---|
| Administrador | Variable `ADMIN_EMAIL` | Variable `ADMIN_PASSWORD` | ADMIN | ACTIVO | — |
| Carlos Ramirez | `carlos@logitrack.com` | `EmpleadoPrueba123` | EMPLEADO | ACTIVO | Bodega Norte |
| Laura Gómez | `laura@logitrack.com` | `EmpleadoPrueba123` | EMPLEADO | ACTIVO | Bodega Central |
| Andrés Torres | `andres@logitrack.com` | `EmpleadoPrueba123` | EMPLEADO | ACTIVO | Bodega Cali |
| Sofía Vargas | `sofia@logitrack.com` | `EmpleadoPrueba123` | EMPLEADO | PENDIENTE | Sin asignar |

Sofía Vargas corresponde a una solicitud de registro pendiente y no podrá iniciar sesión hasta que el administrador apruebe su cuenta y le asigne una bodega.

**Importante:** los usuarios, contraseñas y movimientos incluidos en los datos de prueba tienen fines exclusivamente académicos y de demostración.

## 8. Documentación de la API REST

LogiTrack utiliza Swagger y OpenAPI 3 para documentar los recursos disponibles en la API REST.

La documentación permite consultar los endpoints, métodos HTTP, parámetros, estructuras de solicitud, respuestas y realizar pruebas directamente desde el navegador.

### Acceso a Swagger

- [Swagger UI](http://localhost:8080/swagger-ui/index.html)
- [Especificación OpenAPI en JSON](http://localhost:8080/v3/api-docs)

El backend debe encontrarse en ejecución para acceder a estas direcciones.

<details>
<summary><strong>Visualización general de Swagger UI</strong></summary>

![Documentación Swagger de LogiTrack](pruebas/swagger_general.png)

</details>

### Autenticación mediante JWT

Para acceder a los endpoints protegidos es necesario obtener un token mediante el inicio de sesión.

**Endpoint:**

```http
POST /auth/login
```

**Ejemplo de solicitud:**

```json
{
  "correo": "carlos@logitrack.com",
  "contrasena": "EmpleadoPrueba123"
}
```

Si las credenciales son correctas y el usuario se encuentra activo, el backend devuelve un token JWT junto con la información correspondiente al usuario autenticado.

El token debe incluirse en las solicitudes posteriores mediante la cabecera HTTP `Authorization`:

```http
Authorization: Bearer <TOKEN_JWT>
```

Desde Swagger UI, puede utilizarse el botón **Authorize** para introducir el token y ejecutar los endpoints protegidos según los permisos del usuario autenticado.

Los tokens tienen una duración limitada. Cuando expiran, el usuario debe autenticarse nuevamente.

<details>
<summary><strong>Prueba de un endpoint protegido desde Swagger</strong></summary>

![Ejecución de un endpoint protegido](pruebas/swagger_endpoint.png)

</details>

### Principales endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/auth/login` | Autenticar un usuario. |
| POST | `/auth/register` | Registrar una solicitud de acceso. |
| GET | `/usuarios/pendientes` | Consultar solicitudes pendientes. |
| PUT | `/usuarios/{id}/aprobar` | Aprobar un empleado y asignarle una bodega. |
| DELETE | `/usuarios/{id}/rechazar` | Rechazar una solicitud pendiente. |
| GET | `/departamentos` | Consultar departamentos. |
| GET | `/ciudades` | Consultar ciudades. |
| GET | `/bodegas` | Consultar las bodegas. |
| POST | `/bodegas` | Registrar una bodega. |
| GET | `/categorias` | Consultar categorías. |
| GET | `/productos` | Consultar productos. |
| POST | `/productos` | Registrar un producto. |
| PUT | `/productos/{id}` | Actualizar un producto. |
| DELETE | `/productos/{id}` | Eliminar un producto sin referencias. |
| GET | `/inventarios/bodega/{bodegaId}` | Consultar el inventario de una bodega. |
| GET | `/inventarios/stock-bajo` | Consultar registros con stock inferior a 10 unidades. |
| GET | `/inventarios/stock-total` | Consultar el stock total por producto. |
| POST | `/movimientos` | Registrar una entrada, salida o transferencia. |
| GET | `/movimientos/bodega/{bodegaId}` | Consultar movimientos asociados a una bodega. |
| GET | `/movimientos/fechas` | Consultar movimientos por rango de fechas. |
| GET | `/auditorias` | Consultar las auditorías registradas. |
| GET | `/auditorias/usuario/{usuarioId}` | Consultar auditorías por usuario. |
| GET | `/reportes/bodegas` | Consultar el resumen de las bodegas. |
| GET | `/reportes/productos-mas-movidos` | Consultar los productos más movilizados. |

La documentación completa de los endpoints y sus respectivos permisos se encuentra disponible en Swagger.

### Principales códigos de respuesta HTTP

| Código | Significado |
|---|---|
| `200 OK` | Solicitud procesada correctamente. |
| `201 Created` | Recurso creado correctamente. |
| `204 No Content` | Operación exitosa sin contenido de respuesta. |
| `400 Bad Request` | Solicitud inválida o incumplimiento de una validación. |
| `401 Unauthorized` | Credenciales incorrectas o falta de autenticación válida. |
| `403 Forbidden` | Usuario sin autorización para realizar la operación. |
| `404 Not Found` | Recurso solicitado no encontrado. |
| `409 Conflict` | Conflicto con el estado de los datos o restricciones del sistema. |

## 9. Pruebas y evidencias

Las pruebas manuales de integración tienen como objetivo comprobar la comunicación entre el frontend, la API REST y la base de datos, así como el cumplimiento de las principales reglas de negocio.

Se propone un recorrido que abarca la configuración administrativa de la empresa, la gestión de usuarios, las operaciones de inventario y la consulta de reportes y auditorías.

### Resumen de pruebas

| N.º | Evidencia | Qué demuestra |
|---|---|---|
| 1 | Inicio de sesión del administrador | Autenticación y acceso al panel administrativo. |
| 2 | Dashboard administrativo | Consulta centralizada de inventarios e indicadores empresariales. |
| 3 | Gestión de ubicaciones y bodegas | Registro y organización geográfica de las bodegas. |
| 4 | Gestión de productos | Creación, actualización y eliminación de productos. |
| 5 | Registro y aprobación de empleados | Control de acceso y asignación de bodegas. |
| 6 | Panel del empleado | Diferenciación de roles y consulta del inventario asignado. |
| 7 | Entrada de productos | Incremento de existencias. |
| 8 | Salida de productos | Disminución de existencias. |
| 9 | Transferencia de productos | Actualización del inventario de origen y destino. |
| 10 | Validación de stock insuficiente | Prevención de movimientos que generen existencias negativas. |
| 11 | Historial de movimientos | Consulta y trazabilidad de las operaciones realizadas. |
| 12 | Reportes de inventario | Consulta de stock, capacidad y productos más movilizados. |
| 13 | Auditorías | Identificación del responsable y consulta de los cambios realizados. |

<details>
<summary><strong>1. Inicio de sesión del administrador</strong></summary>

Se introducen las credenciales del administrador inicial para comprobar la autenticación y el acceso a las funcionalidades administrativas.

**Resultado esperado:** acceso al panel del administrador después de validar las credenciales.

![Inicio de sesión del administrador](pruebas/01_login_admin.png)

</details>

<details>
<summary><strong>2. Dashboard administrativo</strong></summary>

Se consulta el panel principal del administrador para visualizar la información consolidada de las bodegas, productos, existencias y capacidad disponible.

**Resultado esperado:** visualización de los indicadores empresariales obtenidos desde la API REST.

![Dashboard administrativo](pruebas/02_dashboard_admin.png)

</details>

<details>
<summary><strong>3. Gestión de ubicaciones y bodegas</strong></summary>

Se registra una nueva bodega asociada a una ciudad, especificando su nombre, dirección y capacidad de almacenamiento.

Posteriormente, se consulta el listado de bodegas para comprobar que el nuevo registro se encuentra disponible.

**Resultado esperado:** registro correcto de la bodega y asociación con su ubicación geográfica.

![Gestión de bodegas](pruebas/03_gestion_bodegas.png)

</details>

<details>
<summary><strong>4. Gestión de productos</strong></summary>

Se registra un producto asociado a una categoría y se actualiza su precio. Adicionalmente, se comprueba la eliminación de un producto de prueba que no tenga referencias en el inventario ni en los movimientos.

**Resultado esperado:** creación, actualización y eliminación de registros según las restricciones de integridad del sistema.

![Gestión de productos](pruebas/04_gestion_productos.png)

</details>

<details>
<summary><strong>5. Registro y aprobación de empleados</strong></summary>

Se consulta una solicitud de registro pendiente y se comprueba que el usuario no puede acceder al sistema antes de ser aprobado.

El administrador aprueba la solicitud y asigna al empleado una bodega.

**Resultado esperado:** cambio del estado del usuario a `ACTIVO` y asignación correcta de la bodega.

![Aprobación y asignación de empleado](pruebas/05_aprobacion_empleado.png)

</details>

<details>
<summary><strong>6. Panel del empleado</strong></summary>

Se inicia sesión con las credenciales del empleado aprobado y se consulta el panel correspondiente a su rol.

**Resultado esperado:** acceso a las funcionalidades de inventario y movimientos de su bodega, sin acceso a las funciones administrativas.

![Panel del empleado](pruebas/06_dashboard_empleado.png)

</details>

<details>
<summary><strong>7. Registro de una entrada de productos</strong></summary>

Se registra una entrada de 100 unidades de un producto en la bodega asignada al empleado, partiendo de un producto sin existencias en dicha bodega.

**Resultado esperado:** registro del movimiento de tipo `ENTRADA` y actualización del stock a 100 unidades.

![Registro de entrada](pruebas/07_entrada.png)

</details>

<details>
<summary><strong>8. Registro de una salida de productos</strong></summary>

Se registra una salida de 20 unidades del producto ingresado anteriormente.

**Resultado esperado:** registro del movimiento de tipo `SALIDA` y disminución del stock de 100 a 80 unidades.

![Registro de salida](pruebas/08_salida.png)

</details>

<details>
<summary><strong>9. Transferencia de productos entre bodegas</strong></summary>

Se realiza una transferencia de 30 unidades del producto hacia otra bodega.

**Resultado esperado:** disminución del stock de la bodega de origen de 80 a 50 unidades e incremento de 30 unidades en la bodega de destino.

![Transferencia de productos](pruebas/09_transferencia.png)

</details>

<details>
<summary><strong>10. Validación de stock insuficiente</strong></summary>

Se intenta registrar una salida de 100 unidades cuando únicamente existen 50 unidades disponibles en la bodega.

**Resultado esperado:** rechazo de la operación mediante un mensaje de error, conservando las 50 unidades disponibles.

![Validación de stock insuficiente](pruebas/10_stock_insuficiente.png)

</details>

<details>
<summary><strong>11. Historial de movimientos</strong></summary>

Se consulta el historial de movimientos asociados a la bodega del empleado después de realizar las operaciones anteriores.

**Resultado esperado:** visualización de las entradas, salidas y transferencias exitosas, incluyendo sus fechas, productos y cantidades.

![Historial de movimientos](pruebas/11_historial_movimientos.png)

</details>

<details>
<summary><strong>12. Reportes de inventario</strong></summary>

Se consultan los reportes administrativos para verificar la distribución de existencias entre las bodegas, la capacidad disponible y los productos más movilizados.

**Resultado esperado:** indicadores coherentes con los movimientos registrados anteriormente.

![Reportes de inventario](pruebas/12_reportes.png)

</details>

<details>
<summary><strong>13. Consulta de auditorías</strong></summary>

Se consultan las auditorías generadas durante las operaciones administrativas y los movimientos de inventario.

Se identifica el usuario responsable, el tipo de operación, la entidad afectada y los valores anteriores y nuevos cuando corresponda.

**Resultado esperado:** trazabilidad de las operaciones y conservación del historial de cambios.

![Consulta de auditorías](pruebas/13_auditorias.png)

</details>

## 10. Autoría

**Valentina Rincon Mayorga**  
Desarrollo de LogiTrack — Sistema de gestión de bodegas e inventarios.

Proyecto académico de programación desarrollado utilizando Java, Spring Boot y MySQL.
