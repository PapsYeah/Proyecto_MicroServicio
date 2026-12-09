# Microservicio API REST - Gestión de Productos

API REST construida con **Spring Boot**, conectada mediante **Spring JDBC** (`JdbcTemplate`) a **MySQL**. Permite crear, consultar, actualizar y eliminar productos (CRUD), con una interfaz web de gestión, soporte CORS, respuestas estandarizadas y registro de eventos.

---

## 📋 Tabla de Contenido
- [Arquitectura y Tecnologías](#-arquitectura-y-tecnologías)
- [Requisitos Previos](#-requisitos-previos)
- [Base de Datos](#-base-de-datos)
  - [Estructura de la tabla `products`](#estructura-de-la-tabla-products)
- [Configuración de la Aplicación](#-configuración-de-la-aplicación)
- [Sistema de Logs](#-sistema-de-logs)
- [Configuración de CORS](#-configuración-de-cors)
- [Documentación de Endpoints](#-documentación-de-endpoints)
  - [1. Consultar Productos (Paginado)](#1-consultar-productos-paginado)
  - [2. Crear Producto](#2-crear-producto)
  - [3. Actualizar Producto](#3-actualizar-producto)
  - [4. Eliminar Producto por ID](#4-eliminar-producto-por-id)
- [Códigos de Estado y Manejo de Errores](#-códigos-de-estado-y-manejo-de-errores)
- [Cómo Ejecutar el Proyecto](#-cómo-ejecutar-el-proyecto)

---

## 🏛 Arquitectura y Tecnologías

El proyecto sigue una arquitectura en capas desacoplada:

```
com.microservicioHSest.api/
├── ApiApplication.java               # Punto de entrada de la aplicación Spring Boot
├── config/
│   └── CorsConfig.java               # Configuración global de CORS para peticiones externas
├── controller/
│   └── ProductoController.java       # Controlador REST (@RestController)
├── dto/
│   ├── ApiResponse.java              # Envoltorio estándar de respuesta (timestamp, status, message, data)
│   └── PageResponse.java             # Estructura de respuesta paginada
├── exception/
│   ├── BadRequestException.java      # Excepción personalizada para solicitudes inválidas (400)
│   ├── ResourceNotFoundException.java# Excepción para recursos no encontrados
│   └── GlobalExceptionHandler.java   # Manejador global centralizado (@RestControllerAdvice)
├── model/
│   └── Producto.java                 # Modelo POJO de la entidad Producto
├── repository/
│   ├── ProductoRepository.java       # Interfaz de acceso a datos JDBC
│   └── ProductoRepositoryImpl.java   # Implementación con JdbcTemplate y RowMapper
└── service/
    ├── ProductoService.java          # Interfaz de lógica de negocio
    └── ProductoServiceImpl.java      # Implementación con validaciones, try-catch y logging
```

- **Lenguaje:** Java 25 (LTS)
- **Framework:** Spring Boot 4.2 / Spring 7
- **Acceso a Datos:** Spring JDBC (`spring-boot-starter-jdbc` con `JdbcTemplate`)
- **Driver de BD:** `mysql-connector-j`
- **Gestor de Dependencias:** Apache Maven Wrapper (`./mvnw`)
- **Base de Datos:** MySQL 8.x / MariaDB

---

## ⚙️ Requisitos Previos

1. **Java JDK 25** instalado y configurado en el `PATH` o `JAVA_HOME`.
2. **MySQL Server** en ejecución en el puerto `3306`.
3. Nombre de la base MySQL, usuario y contraseña configurados para tu instalación.

---

## 🗄 Base de Datos

### Estructura de la tabla `products`

La aplicación usa la tabla `products` de la base `products`. Mapea `name`, `description`, `price` y `stock` a las propiedades `nombre`, `descripcion`, `precio` y `cantidad` de la API. El archivo SQL original no define autoincremento para `id` ni la columna `estado`, necesarios para crear y actualizar productos.

Ejecuta una sola vez en MySQL Workbench la migración `api/src/main/resources/migration-products-mysql.sql` para conservar los IDs actuales, generar IDs nuevos y agregar `estado`. `stock` es entero; la API rechaza cantidades fraccionarias.

No ejecutes `database.sql` ni `api/src/main/resources/schema.sql` sobre esta base ya importada: son scripts de ejemplo para otra tabla (`producto`) y otra base (`microservicio_db`).

---

## 🔧 Configuración de la Aplicación

El archivo `api/src/main/resources/application.properties` conecta con la base `products` en MySQL local (`localhost:3306`). El usuario predeterminado es `root`; si usas otros datos, configura las variables en la terminal antes de iniciar la app:

```powershell
$env:DB_USER="root"
$env:DB_PASSWORD="tu_contraseña"
```

Si tu usuario no tiene contraseña, no definas `DB_PASSWORD`. Para otro nombre de base, establece `$env:DB_NAME="nombre_de_tu_base"`.

---

## 🪵 Sistema de Logs

La aplicación utiliza la abstracción **SLF4J** con **Logback** para persistir los registros:
- **Destino en disco:** Se crea automáticamente la carpeta `logs/` con el archivo `api-productos.log`.
- **Rotación:** Se rotan archivos al alcanzar `10MB`, conservando un historial de hasta 30 días.
- **Trazabilidad:** Cada capa registra eventos clave con niveles apropiados:
  - `INFO`: Inicio de operaciones, resultados satisfactorios y peticiones recibidas.
  - `WARN`: Peticiones erróneas de clientes (argumentos inválidos, IDs negativos, productos inexistentes).
  - `ERROR`: Fallos críticos de servidor, errores de SQL (`DataAccessException`) y excepciones imprevistas con su traza de error completa.
  - `DEBUG`: Consultas SQL generadas con sus parámetros de paginación (`LIMIT` y `OFFSET`).

---

## 🌐 Configuración de CORS

Las peticiones externas de navegadores (clientes React, Angular, Vue, Flutter web, etc.) están autorizadas mediante dos mecanismos complementarios:
1. **Configuración Global (`CorsConfig.java`):** Aplica a todas las rutas `/**`, permitiendo cualquier origen (`*`), todos los métodos HTTP (`GET`, `POST`, `PUT`, `DELETE`, `OPTIONS`, `PATCH`, `HEAD`) y cualquier encabezado.
2. **Anotación de Controlador (`@CrossOrigin`):** Declara explícitamente el soporte CORS a nivel de `@RestController` en `ProductoController`.

---

## 🚀 Documentación de Endpoints

Base URL: `http://localhost:8081/api/productos`

La interfaz web con botones para crear, editar y eliminar productos está en `http://localhost:8081/`. Si abres `/api/productos` en un navegador, se redirige al panel CRUD. Las llamadas que aceptan `application/json` siguen devolviendo la respuesta REST paginada.

### 1. Consultar Productos (Paginado)

Obtiene una lista paginada de productos ordenada por orden de inserción.

- **Método:** `GET`
- **Ruta:** `/api/productos`
- **Query Params:**
  - `page` *(opcional, default: `0`)*: Número de página (base 0).
  - `size` *(opcional, default: `10`)*: Cantidad de elementos por página.

#### Ejemplo de Petición cURL:
```bash
curl -X GET "http://localhost:8081/api/productos?page=0&size=5" \
     -H "Accept: application/json"
```

#### Respuesta Exitosa (200 OK):
```json
{
  "timestamp": "2026-11-23T16:00:00",
  "status": 200,
  "message": "Consulta de productos realizada exitosamente",
  "data": {
    "content": [
      {
        "id": 1,
        "nombre": "Laptop Gamer Asus ROG",
        "descripcion": "Intel Core i7 16GB RAM 512GB SSD RTX 4060",
        "precio": 1250.0,
        "cantidad": 15.0,
        "estado": true
      },
      {
        "id": 2,
        "nombre": "Monitor Samsung 27 Curvo",
        "descripcion": "Resolución Full HD 144Hz panel VA",
        "precio": 220.5,
        "cantidad": 30.0,
        "estado": true
      }
    ],
    "page": 0,
    "size": 5,
    "totalElements": 12,
    "totalPages": 3,
    "first": true,
    "last": false
  }
}
```

#### Respuesta de Error (400 Bad Request):
Ocurre cuando se envía un valor de página negativo o tamaño menor o igual a cero:
```json
{
  "timestamp": "2026-11-23T16:00:05",
  "status": 400,
  "message": "El número de página no puede ser menor a 0.",
  "data": null
}
```

---

### 2. Crear Producto

- **Método:** `POST`
- **Ruta:** `/api/productos`
- **Cuerpo JSON:**
```json
{
  "nombre": "Teclado",
  "descripcion": "Mecánico",
  "precio": 65.0,
  "cantidad": 10,
  "estado": true
}
```

```bash
curl -X POST "http://localhost:8081/api/productos" \
     -H "Content-Type: application/json" \
     -d "{\"nombre\":\"Teclado\",\"descripcion\":\"Mecánico\",\"precio\":65.0,\"cantidad\":10,\"estado\":true}"
```

Devuelve `201 Created` junto con el producto creado.

---

### 3. Actualizar Producto

- **Método:** `PUT`
- **Ruta:** `/api/productos/{id}`
- **Cuerpo JSON:** los mismos campos que en la creación.

Devuelve `200 OK` con el producto actualizado.

---

### 4. Eliminar Producto por ID

Elimina un producto existente en la base de datos a través de su identificador.

- **Método:** `DELETE`
- **Ruta:** `/api/productos/{id}`
- **Parámetros de Ruta:**
  - `id` *(obligatorio, entero positivo)*: ID del producto a eliminar.

#### Ejemplo de Petición cURL:
```bash
curl -X DELETE "http://localhost:8081/api/productos/1" \
     -H "Accept: application/json"
```

#### Respuesta Exitosa (200 OK):
```json
{
  "timestamp": "2026-11-23T16:00:10",
  "status": 200,
  "message": "Producto con ID 1 eliminado exitosamente",
  "data": null
}
```

#### Respuesta de Error (400 Bad Request):
Ocurre cuando el ID es inválido o no existe en la base de datos:
```json
{
  "timestamp": "2026-11-23T16:00:15",
  "status": 400,
  "message": "No se puede eliminar el producto: No existe ningún producto con el ID 999.",
  "data": null
}
```

#### Respuesta de Error (500 Internal Server Error):
Ocurre si hay un problema en la base de datos (por ejemplo, servidor MySQL apagado):
```json
{
  "timestamp": "2026-11-23T16:00:20",
  "status": 500,
  "message": "Error interno al eliminar el producto con ID 1: Error en la base de datos: Communications link failure",
  "data": null
}
```

---

## 🚦 Códigos de Estado y Manejo de Errores

| Código HTTP | Nombre | Cuándo se Genera |
| :--- | :--- | :--- |
| **200** | `OK` | Consulta, actualización o eliminación completada de forma exitosa. |
| **400** | `Bad Request` | Parámetros de paginación inválidos (`page < 0`, `size <= 0`), ID inválido (`id <= 0`), tipos de datos erróneos (ej. enviar letras en `id`), o producto inexistente. |
| **500** | `Internal Server Error` | Fallos de conectividad con MySQL, errores de sintaxis SQL o excepciones inesperadas del servidor. |

Todas las respuestas mantienen el esquema estándar:
```json
{
  "timestamp": "AAAA-MM-DDTHH:mm:ss",
  "status": 200 | 400 | 500,
  "message": "Descripción clara del resultado o error",
  "data": { ... } | null
}
```

---

## 💻 Cómo Ejecutar el Proyecto

### 1. Clonar o ubicarse en la carpeta del proyecto
```powershell
cd c:\Users\Aprendiz\Downloads\api\api
```

### 2. Configurar la variable JAVA_HOME (si es necesario)
```powershell
$env:JAVA_HOME="C:\Program Files\JetBrains\IntelliJ IDEA Community Edition 2025.2.3\jbr"
```

### 3. Compilar el proyecto
```powershell
.\mvnw.cmd clean compile
```

### 4. Ejecutar las pruebas unitarias
```powershell
.\mvnw.cmd test
```

### 5. Iniciar la aplicación
```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación quedará disponible en `http://localhost:8081/api/productos`.
Los logs se escribirán simultáneamente en la consola y en el archivo `logs/api-productos.log`.
#   P r o y e c t o _ M i c r o S e r v i c i o  
 