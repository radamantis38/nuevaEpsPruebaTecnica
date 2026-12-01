# Nueva EPS · Solicitudes de medicamentos

Aplicación full stack basada en servicios para registrar y consultar solicitudes de medicamentos.

| Componente | Tecnología | Responsabilidad |
|---|---|---|
| `authentication/` | Java 21 · Spring Boot 4.2 · Spring Security · JPA | API de autenticación: registro, login y emisión de JWT |
| `eps-services/` | Java 21 · Spring Boot 4.2 · OAuth2 Resource Server · JPA | API de medicamentos y solicitudes (valida el JWT) |
| `frontend/` | React 19 · Vite 8 · React Router 7 · nginx | Interfaz web (login, registro, solicitud, listado paginado) |
| `database/` | MySQL 8.4 | Script SQL del esquema, datos de prueba y modelo entidad-relación |

---

## Inicio rápido (Docker)

**Requisitos:** Docker 24+ con Docker Compose v2.

```bash
git clone https://github.com/radamantis38/nuevaEpsPruebaTecnica.git
cd nuevaEpsPruebaTecnica
cp .env.example .env        # opcional: sin .env se usan los mismos valores por defecto
docker compose up -d --build
```

La primera construcción tarda unos minutos (descarga dependencias de Maven y npm). Cuando termine, abre:

**http://localhost:3000**

### Usuario de prueba

La base de datos se crea con un usuario que ya tiene **30 solicitudes** (POS y NO POS) para revisar la paginación, la búsqueda y el ordenamiento:

| Correo | Contraseña |
|---|---|
| `faparrac@gmail.com` | `EpsTest1234*` |

También puedes crear tu propia cuenta desde **Registrarse**.

### Comandos útiles

```bash
docker compose ps                     # estado de los contenedores
docker compose logs -f eps-services   # logs de un servicio
docker compose down                   # detener (conserva los datos)
docker compose down -v                # detener y borrar la base de datos (al subir se vuelve a crear con los scripts)
```

---

## Entorno de ejecución

### Contenedores y puertos

| Contenedor | Puerto en el host | Puerto interno | Descripción |
|---|---|---|---|
| `eps-frontend` | **3000** | 80 | nginx: sirve el front y hace de proxy hacia las APIs |
| `eps-authentication` | 8081 | 8081 | API de autenticación |
| `eps-services` | 8082 | 8082 | API de medicamentos y solicitudes |
| `eps-mysql` | **3307** | 3306 | MySQL 8.4 (base `eps_db`) |

Si algún puerto está ocupado en tu máquina, cámbialo en `.env` (`FRONTEND_PORT`, `AUTH_PORT`, `EPS_PORT`, `MYSQL_PORT`) y ejecuta `docker compose up -d`.

### Variables de entorno (`.env`)

| Variable | Valor por defecto | Uso |
|---|---|---|
| `MYSQL_ROOT_PASSWORD` | `root` | Contraseña de root de MySQL |
| `MYSQL_USER` / `MYSQL_PASSWORD` | `eps_user` / `eps_pass` | Usuario con el que se conectan los servicios |
| `JWT_SECRET` | `dev-secret-cambiar-en-produccion-minimo-32-caracteres` | Clave HMAC compartida para firmar y validar los JWT (mín. 32 caracteres). **Cambiar en producción.** |
| `*_PORT` | ver tabla de puertos | Puertos expuestos en el host |

### Conexión a la base de datos desde un cliente (DBeaver, Workbench…)

| Host | Puerto | Base | Usuario | Contraseña |
|---|---|---|---|---|
| `localhost` | `3307` | `eps_db` | `eps_user` | `eps_pass` |

En DBeaver puede ser necesario activar `allowPublicKeyRetrieval=true` y `useSSL=false` en *Driver properties*.

### Arquitectura

```
Navegador ──► eps-frontend (nginx :3000)
                 ├─ /                 → aplicación React (SPA)
                 ├─ /api/auth/*  ───► authentication :8081  /auth/*
                 └─ /api/eps/*   ───► eps-services   :8082  /*
                                           │
              authentication ──┐           │
                               ▼           ▼
                          MySQL (eps_db): usuarios | medicamentos, solicitudes
```

- El front llama a rutas relativas (`/api/...`) y nginx las reenvía a cada API, por lo que no se requiere CORS.
- **authentication** guarda los usuarios con la contraseña cifrada (BCrypt) y, en el login, emite un **JWT HS256** con `sub` (correo), `userId`, `nombre`, `iss` y expiración (60 min).
- **eps-services** valida firma, expiración y emisor del JWT con la misma clave y toma el `userId` del token para asociar las solicitudes, sin consultar al servicio de autenticación.
- Base de datos única con responsabilidad separada por tablas: `authentication` administra `usuarios`; `eps-services` administra `medicamentos` y `solicitudes`. En Docker el esquema lo crea el script SQL y Hibernate solo lo **valida** (`ddl-auto=validate`).

---

## Endpoints

Todas las respuestas de error tienen el mismo formato:

```json
{
  "timestamp": "2026-12-01T10:00:00",
  "status": 400,
  "mensaje": "Datos inválidos",
  "errores": { "campo": "detalle del error" }
}
```

### authentication (`http://localhost:8081` · vía front: `/api/auth`)

| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| POST | `/auth/register` | No | Registra un usuario |
| POST | `/auth/login` | No | Inicia sesión y devuelve el JWT |

**POST `/auth/register`**

```json
{ "nombre": "Ana Pérez", "email": "ana@correo.com", "password": "Secreta123!" }
```

- `201` → `{ "id", "nombre", "email", "fechaCreacion" }` (nunca devuelve la contraseña)
- `400` → datos inválidos · `409` → el correo ya está registrado

Política de contraseña: 8 a 72 caracteres, al menos una mayúscula, una minúscula, un número y un carácter especial, sin espacios.

**POST `/auth/login`**

```json
{ "email": "faparrac@gmail.com", "password": "EpsTest1234*" }
```

- `200` → `{ "token", "tipo": "Bearer", "expiraEnSegundos": 3600, "usuario": { ... } }`
- `400` → faltan datos · `401` → correo o contraseña incorrectos

### eps-services (`http://localhost:8082` · vía front: `/api/eps`)

Todos requieren el encabezado `Authorization: Bearer <token>`; sin token o con token inválido/expirado responden `401`.

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/medicamentos` | Catálogo de medicamentos (POS y NO POS) |
| POST | `/solicitudes` | Crea una solicitud para el usuario del token |
| GET | `/solicitudes` | Lista paginada de las solicitudes del usuario del token |

**POST `/solicitudes`**

```json
{
  "medicamentoId": 9,
  "numeroOrden": "ORD-2026-0001",
  "direccion": "Calle 10 # 5-20, Bogotá",
  "telefono": "3001234567",
  "correo": "ana@correo.com"
}
```

- Si el medicamento es **NO POS**, `numeroOrden`, `direccion`, `telefono` y `correo` son **obligatorios**. Si es POS, basta con `medicamentoId` (los demás campos se ignoran).
- Formatos: `telefono` de 7 a 15 dígitos (puede iniciar con `+`), `correo` válido.
- `201` → solicitud creada · `400` → datos inválidos o faltantes · `404` → el medicamento no existe

**GET `/solicitudes`**

| Parámetro | Valores | Por defecto |
|---|---|---|
| `page` | 0, 1, 2… | `0` |
| `size` | 1 a 50 | `10` |
| `q` | texto (búsqueda parcial por nombre de medicamento, sin distinguir mayúsculas ni tildes) | — |
| `sort` | `fecha` \| `medicamento` \| `tipo` | `fecha` |
| `dir` | `asc` \| `desc` | `desc` |

Respuesta `200`:

```json
{
  "content": [ { "id": 30, "medicamento": { ... }, "numeroOrden": "...", "fechaCreacion": "..." } ],
  "page": 0, "size": 10, "totalElements": 30, "totalPages": 3, "first": true, "last": false
}
```

### Ejemplo con curl

```bash
TOKEN=$(curl -s -H 'Content-Type: application/json' \
  -d '{"email":"faparrac@gmail.com","password":"EpsTest1234*"}' \
  http://localhost:8081/auth/login | sed -E 's/.*"token":"([^"]+)".*/\1/')

curl -s -H "Authorization: Bearer $TOKEN" "http://localhost:8082/solicitudes?page=0&size=5&sort=medicamento&dir=asc"
```

---

## Frontend

| Ruta | Acceso | Pantalla |
|---|---|---|
| `/login` | Sin sesión | Inicio de sesión |
| `/registro` | Sin sesión | Registro (con validación de la política de contraseña en vivo) |
| `/solicitudes/nueva` | Con sesión | Formulario de solicitud; si el medicamento es NO POS muestra el formulario adicional |
| `/solicitudes` | Con sesión | Listado paginado con búsqueda y ordenamiento; el estado queda en la URL (`?pagina=2&q=ina&orden=medicamento&dir=asc`) |

- Las rutas protegidas redirigen a `/login` y, tras iniciar sesión, regresan a la página solicitada.
- Si el token expira, la sesión se cierra automáticamente y se muestra un aviso.
- Validación en el cliente antes de enviar y visualización de los errores por campo que devuelve el backend.

---

## Base de datos

- [`database/eps_db.sql`](database/eps_db.sql): crea las tablas `usuarios`, `medicamentos` y `solicitudes` (llaves foráneas, índices y restricciones) y carga el catálogo de 13 medicamentos (8 POS y 5 NO POS).
- [`database/datos_prueba.sql`](database/datos_prueba.sql): usuario de prueba y 30 solicitudes.
- [`database/modelo-er.md`](database/modelo-er.md): modelo entidad-relación.

Docker ejecuta ambos scripts automáticamente la primera vez que se crea el volumen de MySQL. Para aplicarlos manualmente en otro servidor MySQL 8:

```bash
mysql -u root -p < database/eps_db.sql
mysql -u root -p < database/datos_prueba.sql   # opcional
```

```mermaid
erDiagram
    USUARIOS ||--o{ SOLICITUDES : "realiza"
    MEDICAMENTOS ||--o{ SOLICITUDES : "es solicitado en"
    USUARIOS { BIGINT id PK
               VARCHAR nombre
               VARCHAR email UK
               VARCHAR password
               DATETIME fecha_creacion }
    MEDICAMENTOS { BIGINT id PK
                   VARCHAR codigo UK
                   VARCHAR nombre
                   VARCHAR presentacion
                   VARCHAR tipo }
    SOLICITUDES { BIGINT id PK
                  BIGINT usuario_id FK
                  BIGINT medicamento_id FK
                  VARCHAR numero_orden
                  VARCHAR direccion
                  VARCHAR telefono
                  VARCHAR correo
                  DATETIME fecha_creacion }
```

---

## Desarrollo local (sin Docker)

**Requisitos:** JDK 21, Node.js 22+.

Sin Docker, cada backend usa **H2 en memoria** (eps-services carga el catálogo de medicamentos con `data.sql`); los datos se pierden al reiniciar.

```bash
# Terminal 1
cd authentication && ./mvnw spring-boot:run      # http://localhost:8081

# Terminal 2
cd eps-services && ./mvnw spring-boot:run        # http://localhost:8082

# Terminal 3
cd frontend && npm install && npm run dev        # http://localhost:5173 (Vite reenvía /api/* a los backends)
```

Para usar MySQL en local, levanta solo la base con `docker compose up -d mysql` y define `SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3307/eps_db`, `SPRING_DATASOURCE_USERNAME=eps_user` y `SPRING_DATASOURCE_PASSWORD=eps_pass`.

---

## Pruebas

```bash
cd authentication && ./mvnw test   # 30 pruebas
cd eps-services && ./mvnw test     # 28 pruebas
```

- **Servicios** (`AuthService`, `SolicitudService`, `MedicamentoService`): pruebas unitarias con Mockito, repositorios mockeados.
- **Controladores** (`@WebMvcTest`): códigos HTTP, validaciones, formato de errores y seguridad (401 sin token, JWT simulado).
- **Validaciones**: política de contraseña (`@PasswordSegura`), filtros y ordenamiento de solicitudes, generación y validación de JWT.

---

## Estructura del proyecto

```
├── authentication/              API de autenticación
│   └── src/main/java/.../authentication
│       ├── controller/          AuthController
│       ├── service/             AuthService (registro, login)
│       ├── repository/          UsuarioRepository
│       ├── entity/              Usuario
│       ├── dto/                 Requests/responses (records) y ErrorResponse
│       ├── security/            SecurityConfig, JwtService, JwtProperties
│       ├── validation/          @PasswordSegura
│       └── exception/           Excepciones de negocio y GlobalExceptionHandler
├── eps-services/                API de medicamentos y solicitudes
│   └── src/main/java/.../epsservices
│       ├── controller/          MedicamentoController, SolicitudController
│       ├── service/             MedicamentoService, SolicitudService (regla NO POS)
│       ├── repository/          MedicamentoRepository, SolicitudRepository
│       ├── entity/              Medicamento, Solicitud, TipoMedicamento
│       ├── dto/                 Requests/responses, PageResponse, FiltroSolicitudes
│       ├── security/            SecurityConfig (JWT), UsuarioActual, entry point 401
│       └── exception/           Excepciones y GlobalExceptionHandler
├── frontend/                    React + Vite
│   ├── src/api/                 Cliente HTTP y llamadas a las APIs
│   ├── src/auth/                Contexto de sesión y protección de rutas
│   ├── src/layouts/             Layouts (público, autenticado)
│   ├── src/pages/               Una página por ruta
│   ├── src/components/          Formularios, listado, campos
│   └── nginx/default.conf       SPA + proxy /api
├── database/                    Script SQL, datos de prueba y modelo ER
├── docker-compose.yml
└── .env.example
```
