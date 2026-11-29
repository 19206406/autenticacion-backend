# Autenticación – Backend

API REST para **registro, inicio y cierre de sesión de usuarios** y para la **gestión de su perfil** (relación uno a uno con el usuario), construida con Spring Boot y PostgreSQL. La autenticación se basa en **sesiones del servidor** (cookie `JSESSIONID`), no en tokens.

Proyecto académico de la asignatura **Técnicas de Programación y Laboratorio** – Universidad de Antioquia.

> El cliente web que consume esta API está en **[autenticacion-frontend](https://github.com/19206406/autenticacion-frontend)**.

# Integrantes

- Sebastian Urrego Graciano
- Juan David Ortiz Diaz
- Olger Rafael Mercado Álvarez Mercado
- Juan Esteban Ballesteros Sanchez

---

## Tabla de contenido

- [Integrantes](#integrantes)
- [Tecnologías](#tecnologías)
- [Funcionalidades](#funcionalidades)
- [Arquitectura](#arquitectura)
- [Requisitos previos](#requisitos-previos)
- [Configuración](#configuración)
- [Ejecución](#ejecución)
- [Documentación de la API (Swagger)](#documentación-de-la-api-swagger)
- [Endpoints](#endpoints)
- [Base de datos](#base-de-datos)
- [Seguridad](#seguridad)
- [Solución de problemas](#solución-de-problemas)

---

## Tecnologías

| Tecnología        | Versión         | Uso                                                 |
| ----------------- | --------------- | --------------------------------------------------- |
| Java              | 21              | Lenguaje                                            |
| Spring Boot       | 4.1.3           | Framework (Web MVC, Security, Data JPA, Validation) |
| Spring Security   | —               | Autenticación por sesión y cifrado con BCrypt       |
| PostgreSQL        | 14+ recomendado | Base de datos                                       |
| Flyway            | —               | Migraciones del esquema                             |
| springdoc-openapi | 3.2.1           | Documentación OpenAPI / Swagger UI                  |
| Maven Wrapper     | —               | Compilación (no hace falta instalar Maven)          |

## Funcionalidades

- **Registro de usuarios** con validaciones:
  - Nombre completo obligatorio (máximo 100 caracteres).
  - Correo con formato válido y **único**. Se normaliza (sin espacios y en minúsculas) antes de guardarlo.
  - Contraseña de **mínimo 8 caracteres, con al menos una mayúscula y un número** (máximo 72 bytes, el límite de BCrypt).
  - Confirmación de contraseña.
- **Inicio de sesión** con correo y contraseña, que crea una sesión HTTP en el servidor.
- **Cierre de sesión**, que invalida la sesión y elimina la cookie.
- **Consulta de usuarios** (solo con sesión activa).
- **Perfil de usuario** (solo con sesión activa). Cada usuario puede tener **un único perfil** (relación uno a uno), que se puede **crear, actualizar y consultar**. Todos los campos son obligatorios:
  - Tipo de documento: `CC`, `TI`, `CE` o `PASAPORTE`.
  - Número de documento **único** (máximo 30 caracteres).
  - Dirección (máximo 255 caracteres) y ciudad (máximo 100 caracteres).
  - Teléfono de **7 a 15 dígitos**.
  - Fecha de nacimiento, que debe ser una **fecha pasada**.
- **Errores en JSON con formato uniforme**, gestionados por un manejador global de excepciones.
- **Creación automática de la base de datos** si todavía no existe en PostgreSQL.

## Arquitectura

El proyecto sigue una arquitectura en capas y cada capa depende de **interfaces**, no de implementaciones concretas:

```
Controller  →  Service (IAuthenticationService / IUserService / IUserProfileService)
                  →  Repository (IUserRepository / IUserProfileRepository)  →  Spring Data JPA  →  PostgreSQL
```

Todas las interfaces están en el paquete `interfaces/`, separadas de sus implementaciones.

### Estructura de carpetas

```
src/main/java/com/udea/tecnica/authentication_backend
├── AuthenticationBackendApplication.java   # Punto de entrada
├── config/
│   ├── CorsConfig.java                     # Orígenes permitidos para el frontend
│   ├── OpenApiConfig.java                  # Metadatos de Swagger
│   ├── SecurityConfig.java                 # Reglas de acceso, sesión, logout, BCrypt
│   └── database/                           # Creación automática de la BD en PostgreSQL
├── controller/                             # Endpoints REST (/api/auth, /api/users, /api/users/{userId}/profile)
├── dto/                                    # Objetos de petición y respuesta (records), incluidos los del perfil
├── exception/                              # Excepciones propias + GlobalExceptionHandler
├── interfaces/                             # Contratos de servicios y repositorios (IUserService, IUserProfileRepository, ...)
├── model/                                  # Entidades JPA User y UserProfile, y el enum DocumentType
├── repository/                             # Implementaciones de los repositorios y repositorio JPA del perfil (jpa/)
├── security/                               # CustomUserDetailsService (carga usuarios para Spring Security)
├── service/                                # Lógica de negocio (registro, login, consultas y perfil)
└── util/                                   # EmailNormalizer

src/main/resources
├── application.properties                  # Configuración
└── db/migration/                           # Scripts de Flyway
    ├── V1__create_users_table.sql
    └── V2__create_user_profiles_table.sql
```

## Requisitos previos

- **JDK 21**
- **PostgreSQL** en ejecución, con un usuario que tenga permiso para crear bases de datos (si se usa la creación automática).
- No hace falta instalar Maven porque el proyecto incluye `mvnw` / `mvnw.cmd`.

## Configuración

La configuración se lee de variables de entorno o de un archivo **`.env`** en la raíz del proyecto, que ya está ignorado por git. Todas las variables tienen un valor por defecto:

| Variable              | Valor por defecto  | Descripción                                 |
| --------------------- | ------------------ | ------------------------------------------- |
| `DB_HOST`             | `localhost`        | Host de PostgreSQL                          |
| `DB_PORT`             | `5432`             | Puerto de PostgreSQL                        |
| `DB_NAME`             | `autenticacion_db` | Nombre de la base de datos                  |
| `DB_USERNAME`         | `postgres`         | Usuario                                     |
| `DB_PASSWORD`         | _(vacío)_          | Contraseña                                  |
| `DB_MAINTENANCE_NAME` | `postgres`         | BD a la que se conecta para crear `DB_NAME` |
| `DB_AUTO_CREATE`      | `true`             | Crea la BD si no existe                     |
| `JPA_SHOW_SQL`        | `false`            | Muestra en consola el SQL generado          |

Ejemplo de `.env`:

```properties
DB_HOST=localhost
DB_PORT=5432
DB_NAME=autenticacion_db
DB_USERNAME=postgres
DB_PASSWORD=tu_contraseña
```

**CORS:** por defecto se aceptan peticiones desde `http://localhost:5500` y `http://127.0.0.1:5500`, que es el puerto de Live Server. Para usar otros orígenes, define la propiedad `app.cors.allowed-origins` con una lista separada por comas:

```properties
app.cors.allowed-origins=http://localhost:5500,http://localhost:3000
```

## Ejecución

```bash
# Linux / macOS / Git Bash
./mvnw spring-boot:run

# Windows (CMD / PowerShell)
mvnw.cmd spring-boot:run
```

La API queda disponible en **http://localhost:8080**.

Para generar el `.jar`:

```bash
./mvnw clean package
java -jar target/autenticacion-backend-0.0.1-SNAPSHOT.jar
```

## Documentación de la API (Swagger)

Con la aplicación en ejecución:

- Swagger UI: **http://localhost:8080/swagger-ui.html**
- Especificación OpenAPI (JSON): http://localhost:8080/v3/api-docs

## Endpoints

| Método | Ruta                 | ¿Requiere sesión? | Descripción                            | Respuestas          |
| ------ | -------------------- | ----------------- | -------------------------------------- | ------------------- |
| `POST` | `/api/auth/register` | No                | Registra un usuario (no inicia sesión) | `201`, `400`, `409` |
| `POST` | `/api/auth/login`    | No                | Valida credenciales y crea la sesión   | `200`, `400`, `401` |
| `POST` | `/api/auth/logout`   | No                | Cierra la sesión y borra la cookie     | `204`               |
| `GET`  | `/api/users`         | **Sí**            | Lista todos los usuarios               | `200`, `401`        |
| `GET`  | `/api/users/{id}`    | **Sí**            | Obtiene un usuario por id              | `200`, `401`, `404` |
| `POST` | `/api/users/{userId}/profile` | **Sí**   | Crea el perfil del usuario             | `201`, `400`, `401`, `404`, `409` |
| `PUT`  | `/api/users/{userId}/profile` | **Sí**   | Reemplaza todos los datos del perfil   | `200`, `400`, `401`, `404`, `409` |
| `GET`  | `/api/users/{userId}/profile` | **Sí**   | Obtiene el perfil del usuario          | `200`, `401`, `404` |

### Registro

`POST /api/auth/register`

```json
{
  "fullName": "Ana Pérez",
  "email": "ana@correo.com",
  "password": "Clave123",
  "confirmPassword": "Clave123"
}
```

Respuesta `201 Created`:

```json
{
  "message": "Usuario registrado correctamente",
  "user": { "id": 1, "fullName": "Ana Pérez", "email": "ana@correo.com" }
}
```

### Inicio de sesión

`POST /api/auth/login`

```json
{ "email": "ana@correo.com", "password": "Clave123" }
```

Respuesta `200 OK` (incluye el encabezado `Set-Cookie: JSESSIONID=...`):

```json
{
  "message": "Inicio de sesión exitoso",
  "user": { "id": 1, "fullName": "Ana Pérez", "email": "ana@correo.com" }
}
```

### Perfil de usuario

`POST /api/users/{userId}/profile` (crear) y `PUT /api/users/{userId}/profile` (actualizar) reciben el mismo cuerpo. En el `PUT` se envían **todos** los campos:

```json
{
  "documentType": "CC",
  "documentNumber": "1020304050",
  "address": "Calle 10 # 20-30",
  "city": "Medellín",
  "phone": "3001234567",
  "birthDate": "2000-05-15"
}
```

Respuesta `201 Created` (crear), `200 OK` (actualizar) o `200 OK` (`GET /api/users/{userId}/profile`):

```json
{
  "id": 1,
  "userId": 1,
  "documentType": "CC",
  "documentNumber": "1020304050",
  "address": "Calle 10 # 20-30",
  "city": "Medellín",
  "phone": "3001234567",
  "birthDate": "2000-05-15"
}
```

Errores propios del perfil:

| Código | Mensaje                                     | Cuándo ocurre                                     |
| ------ | ------------------------------------------- | ------------------------------------------------- |
| `404`  | `Usuario no encontrado`                     | El `userId` no existe.                            |
| `404`  | `Perfil no encontrado`                      | El usuario existe pero todavía no tiene perfil.   |
| `409`  | `El usuario ya tiene un perfil`             | Se intenta crear un segundo perfil (`POST`).      |
| `409`  | `El número de documento ya está registrado` | Otro usuario ya tiene ese número de documento.    |

### Formato de error

Todos los errores tienen la misma estructura:

```json
{
  "status": 409,
  "message": "El correo ya se encuentra registrado",
  "date": "2026-11-27T10:15:30.123"
}
```

### Probar con `curl`

```bash
# Registrar
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Ana Pérez","email":"ana@correo.com","password":"Clave123","confirmPassword":"Clave123"}'

# Iniciar sesión y guardar la cookie
curl -c cookies.txt -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"ana@correo.com","password":"Clave123"}'

# Consultar usuarios con la sesión
curl -b cookies.txt http://localhost:8080/api/users

# Crear el perfil del usuario 1
curl -b cookies.txt -X POST http://localhost:8080/api/users/1/profile \
  -H "Content-Type: application/json" \
  -d '{"documentType":"CC","documentNumber":"1020304050","address":"Calle 10 # 20-30","city":"Medellín","phone":"3001234567","birthDate":"2000-05-15"}'

# Actualizar el perfil del usuario 1
curl -b cookies.txt -X PUT http://localhost:8080/api/users/1/profile \
  -H "Content-Type: application/json" \
  -d '{"documentType":"CC","documentNumber":"1020304050","address":"Carrera 50 # 10-20","city":"Bogotá","phone":"3109876543","birthDate":"2000-05-15"}'

# Consultar el perfil del usuario 1
curl -b cookies.txt http://localhost:8080/api/users/1/profile

# Cerrar sesión
curl -b cookies.txt -X POST http://localhost:8080/api/auth/logout
```

## Base de datos

**Flyway** gestiona el esquema y aplica al arrancar los scripts de `src/main/resources/db/migration`. Hibernate está configurado con `ddl-auto=validate`, así que **solo valida** que las entidades coincidan con las tablas y nunca las modifica.

Tabla `users`:

| Columna         | Tipo                       | Restricciones                           |
| --------------- | -------------------------- | --------------------------------------- |
| `id`            | `BIGINT`                   | PK, identidad                           |
| `full_name`     | `VARCHAR(100)`             | `NOT NULL`                              |
| `email`         | `VARCHAR(255)`             | `NOT NULL`, `UNIQUE`                    |
| `password_hash` | `VARCHAR(255)`             | `NOT NULL` (hash BCrypt)                |
| `created_at`    | `TIMESTAMP WITH TIME ZONE` | `NOT NULL`, por defecto la fecha actual |

Tabla `user_profiles` (relación **uno a uno** con `users`):

| Columna           | Tipo           | Restricciones                                                  |
| ----------------- | -------------- | -------------------------------------------------------------- |
| `id`              | `BIGINT`       | PK, identidad                                                  |
| `user_id`         | `BIGINT`       | `NOT NULL`, `UNIQUE`, FK a `users(id)` con `ON DELETE CASCADE` |
| `document_type`   | `VARCHAR(20)`  | `NOT NULL` (`CC`, `TI`, `CE`, `PASAPORTE`)                     |
| `document_number` | `VARCHAR(30)`  | `NOT NULL`, `UNIQUE`                                           |
| `address`         | `VARCHAR(255)` | `NOT NULL`                                                     |
| `city`            | `VARCHAR(100)` | `NOT NULL`                                                     |
| `phone`           | `VARCHAR(15)`  | `NOT NULL`                                                     |
| `birth_date`      | `DATE`         | `NOT NULL`                                                     |

La restricción `UNIQUE` sobre `user_id` es la que garantiza que cada usuario tenga como máximo un perfil. En JPA la relación es unidireccional: `UserProfile` tiene un `@OneToOne` hacia `User`, y `User` no conoce su perfil.

Si hace falta cambiar el esquema, crea un nuevo script `V3__descripcion.sql`. **No modifiques una migración que ya se aplicó.**

## Seguridad

- **Contraseñas** cifradas con **BCrypt**. Nunca se guardan ni se devuelven en texto plano.
- **Sesión del servidor**: cookie `JSESSIONID` con `HttpOnly`, `SameSite=Lax` y expiración de **30 minutos** de inactividad. Al iniciar sesión se cambia el id de sesión para prevenir la fijación de sesión.
- **CORS** restringido a los orígenes configurados, con `allowCredentials=true` para que el navegador envíe la cookie.
- **CSRF desactivado** para simplificar el consumo desde el frontend del proyecto. En producción se recomienda activarlo o reforzar `SameSite`.
- Las rutas no autorizadas responden **`401`/`403` en JSON**, no con una página HTML de login.
- Ante credenciales inválidas siempre se responde _"Correo o contraseña inválidos"_, para no revelar si el correo existe.

## Solución de problemas

| Problema                                    | Posible causa / solución                                                                                              |
| ------------------------------------------- | --------------------------------------------------------------------------------------------------------------------- |
| `Connection refused` al arrancar            | PostgreSQL no está en ejecución o `DB_HOST`/`DB_PORT` no son correctos.                                               |
| `password authentication failed`            | Revisa `DB_USERNAME` y `DB_PASSWORD` en el `.env`.                                                                    |
| Error de validación de esquema de Hibernate | La BD tiene tablas que no coinciden con las migraciones. Usa una BD limpia o agrega una migración.                    |
| El navegador bloquea la petición por CORS   | El origen del frontend no está en `app.cors.allowed-origins`.                                                         |
| `Port 8080 was already in use`              | Otro proceso usa el puerto. Ciérralo o usa `--server.port=8081`. Si cambias el puerto, actualiza también el frontend. |
