# Modelo entidad-relación

```mermaid
erDiagram
    USUARIOS ||--o{ SOLICITUDES : "realiza"
    MEDICAMENTOS ||--o{ SOLICITUDES : "es solicitado en"

    USUARIOS {
        BIGINT id PK
        VARCHAR nombre
        VARCHAR email UK
        VARCHAR password "hash BCrypt"
        DATETIME fecha_creacion
    }

    MEDICAMENTOS {
        BIGINT id PK
        VARCHAR codigo UK
        VARCHAR nombre
        VARCHAR presentacion
        VARCHAR tipo "POS | NO_POS"
    }

    SOLICITUDES {
        BIGINT id PK
        BIGINT usuario_id FK
        BIGINT medicamento_id FK
        VARCHAR numero_orden "obligatorio si NO_POS"
        VARCHAR direccion "obligatorio si NO_POS"
        VARCHAR telefono "obligatorio si NO_POS"
        VARCHAR correo "obligatorio si NO_POS"
        DATETIME fecha_creacion
    }
```

| Relación | Cardinalidad | Descripción |
|---|---|---|
| usuarios → solicitudes | 1 : N | Un usuario puede registrar muchas solicitudes; cada solicitud pertenece a un usuario. |
| medicamentos → solicitudes | 1 : N | Un medicamento puede estar en muchas solicitudes; cada solicitud es de un medicamento. |

**Responsabilidad por servicio:** `authentication` administra `usuarios`; `eps-services` administra `medicamentos` y `solicitudes`. El servicio de solicitudes obtiene el `usuario_id` del JWT (claim `userId`), sin consultar al servicio de autenticación.
