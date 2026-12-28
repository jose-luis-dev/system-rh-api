# backend-systemApi_rh

API REST para el registro y gestión de empleados de un sistema básico de recursos humanos. Proyecto de portafolio backend con Java y Spring Boot.

> **English summary:** backend-systemApi_rh is a REST API for managing employee records (HR), built with Java 21 and Spring Boot 4. It provides full CRUD operations, input validation, consistent error responses, OpenAPI/Swagger documentation, database migrations with Flyway, and unit tests for the service and web layers. To run it you need Java 21, a MySQL server and a few environment variables (see the table below).

## Tecnologías

| Tecnología                | Uso |
|---------------------------|---|
| Java 21                   | Lenguaje |
| Spring Boot 4.0.8         | Framework (Spring MVC, Spring Data JPA, Bean Validation) |
| MySQL 8.0.44              | Base de datos |
| Flyway                    | Migraciones de la base de datos |
| springdoc-openapi 3.0.3   | Documentación OpenAPI / Swagger UI |
| Lombok                    | Reducción de código repetitivo |
| JUnit 5, Mockito, MockMvc | Pruebas automatizadas |
| Maven (wrapper incluido)  | Construcción y dependencias |

## Requisitos previos

- JDK 21
- Un servidor MySQL en ejecución (el usuario necesita permiso para crear bases de datos si usas el perfil `dev`)
- No necesitas instalar Maven: el proyecto incluye `mvnw`

## Variables de entorno

La aplicación no guarda credenciales en el código ni en los archivos de configuración. Todo dato sensible se lee de variables de entorno.

| Variable | Obligatoria | Valor por defecto | Descripción |
|---|---|---|---|
| `DB_HOST` | Sí | — | Host del servidor MySQL. Se usa el puerto 3306 y la base `recursos_humanos_db` |
| `DB_USER_SQL` | Sí | — | Usuario de MySQL |
| `DB_PASSWORD` | Sí | — | Contraseña del usuario de MySQL |
| `SPRING_PROFILES_ACTIVE` | No | `dev` | Perfil de Spring activo |
| `CORS_ALLOWED_ORIGINS` | No | `http://localhost:4200` | Origen permitido por CORS (el del front) |
| `SWAGGER_ENABLED` | No | `false` | Activa Swagger UI y `/v3/api-docs`. En el perfil `dev` siempre están activos |

> Por seguridad nunca se sube credenciales reales al repositorio.

## Cómo ejecutar el proyecto

1. Clona el repositorio y entra a la carpeta del proyecto.
2. Verifica que MySQL esté en ejecución.
3. Define las variables de entorno y arranca la aplicación.

**PowerShell (Windows):**

```powershell
$env:DB_HOST = "localhost"
$env:DB_USER_SQL = "tu_usuario"
$env:DB_PASSWORD = "tu_contraseña"
.\mvnw spring-boot:run
```

**Bash (Linux / macOS):**

```bash
export DB_HOST=localhost
export DB_USER_SQL=tu_usuario
export DB_PASSWORD=tu_contraseña
./mvnw spring-boot:run
```

**IntelliJ IDEA:** en *Run → Edit Configurations → Environment variables* agrega las tres variables y ejecuta `RrhhApplication`.

Notas:

- Con el perfil `dev` (el predeterminado), la base `recursos_humanos_db` se crea sola si no existe. Con cualquier otro perfil debes crearla antes: `CREATE DATABASE recursos_humanos_db;`
- Al arrancar, Flyway aplica las migraciones de `src/main/resources/db/migration`. Hibernate solo válida el esquema (`ddl-auto: validate`), no lo modifica.
- La API queda disponible en `http://localhost:8080`.

## Documentación de la API (Swagger)

Con el perfil `dev`, o con `SWAGGER_ENABLED=true`:

- Interfaz: `http://localhost:8080/swagger-ui/index.html`
- Especificación OpenAPI (JSON): `http://localhost:8080/v3/api-docs`

Fuera de esos casos la documentación está desactivada, para no exponerla por accidente.

## Endpoints

Ruta base: `/employees`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| `GET` | `/employees` | Lista todos los empleados | 200 |
| `GET` | `/employees/{employeeNumber}` | Busca un empleado por su número | 200, 404 |
| `GET` | `/employees/search?name=` | Busca empleados por nombre (coincidencia parcial, sin distinguir mayúsculas) | 200, 400 |
| `POST` | `/employees` | Crea un empleado | 201, 400 |
| `PUT` | `/employees/{employeeNumber}` | Actualiza un empleado | 200, 400, 404 |
| `DELETE` | `/employees/{employeeNumber}` | Elimina un empleado | 204, 404 |

### Datos del empleado

| Campo | Reglas |
|---|---|
| `name` | Obligatorio, máximo 100 caracteres |
| `department` | Opcional, máximo 50 caracteres |
| `salary` | Obligatorio, mayor a cero, hasta 8 enteros y 2 decimales |
| `employeeNumber` | Lo asigna el sistema al crear al empleado, con el formato `EMP-0001`. No se envía en el cuerpo |

El cuerpo de la petición rechaza campos desconocidos.

## Ejemplos de uso

### Crear un empleado

```bash
curl -i -X POST http://localhost:8080/employees \
  -H "Content-Type: application/json" \
  -d '{"name": "María López", "department": "Operaciones", "salary": 15000.50}'
```

Respuesta `201 Created`, con el header `Location: http://localhost:8080/employees/EMP-0001`:

```json
{
  "name": "María López",
  "department": "Operaciones",
  "salary": 15000.50,
  "employeeNumber": "EMP-0001"
}
```

### Formato de error

Todos los errores usan la misma estructura. Ejemplo de un `400` por datos inválidos:

```json
{
  "success": false,
  "error": "BAD_REQUEST",
  "message": "Uno o más campos contienen datos inválidos",
  "details": [
    { "field": "name", "message": "El nombre es obligatorio" }
  ]
}
```

Ejemplo de un `404` al buscar un empleado inexistente:

```json
{
  "success": false,
  "error": "NOT_FOUND",
  "message": "Empleado no encontrado con el número: EMP-9999",
  "details": []
}
```

Los errores inesperados responden `500` con un mensaje genérico, sin exponer detalles internos.

## Pruebas

```powershell
.\mvnw test "-Dtest=EmployeeServiceTest,EmployeeControllerTest"
```

| Clase | Qué cubre |
|---|---|
| `EmployeeServiceTest` (11 pruebas) | Lógica del service con JUnit 5 y Mockito, sin Spring ni base de datos |
| `EmployeeControllerTest` (17 pruebas) | Capa web con `@WebMvcTest` y MockMvc: códigos HTTP, JSON, header `Location`, validaciones y formato de errores |

> `.\mvnw test` sin filtro también ejecuta `RrhhApplicationTests`, que arranca la aplicación completa y requiere MySQL y las variables de entorno.

## Estructura del proyecto

```
src/main/java/com/systemapi/rrhh
├── config        Configuración (CORS, OpenAPI)
├── controller    Controllers REST
├── dto           Objetos de petición y respuesta
├── exception     Excepciones propias, ErrorResponse y GlobalExceptionHandler
├── mapper        Conversión entre entidades y DTOs
├── model         Entidades JPA
├── repository    Repositorios Spring Data
└── service       Lógica de negocio

src/main/resources
├── application.yaml        Configuración general
├── application-dev.yaml    Configuración del perfil dev
└── db/migration            Migraciones de Flyway
```

## Limitaciones conocidas y mejoras futuras

- **Sin control de duplicados:** crear dos veces el mismo empleado genera dos registros con distinto `employeeNumber`. Evitarlo requiere un dato único (por ejemplo, correo o RFC) y una restricción en la base de datos.
- **Sin paginación:** `GET /employees` devuelve todos los registros.
- **Sin autenticación ni autorización:** la API no incluye Spring Security.
- **Pruebas de integración pendientes:** las pruebas actuales usan mocks. Falta probar contra un MySQL real con Testcontainers.

## Licencia

Este proyecto está bajo la licencia MIT. Consulta el archivo [LICENSE](LICENSE).

## Autor

**Jose Luis Alvarado (LuisCode)** — Backend Java Developer

- GitHub: [jose-luis-dev](https://github.com/jose-luis-dev)
- LinkedIn: [Jose Luis Alvarado](https://www.linkedin.com/in/jose-alvarado-devdata)