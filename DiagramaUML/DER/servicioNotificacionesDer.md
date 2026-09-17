```mermaid
erDiagram
    DESTINATARIO {
        uuid destinatario_id PK
        uuid destinatario_externo_id UK
        varchar nombre
    }

    NOTIFICACION {
        uuid notificacion_id PK
        uuid destinatario_id FK
        varchar medio_contacto_tipo
        varchar medio_contacto_valor
        varchar mensaje
        varchar estado
        datetime fecha_creacion
        datetime fecha_envio
        boolean leida
        datetime fecha_leida
    }

    DESTINATARIO ||--o{ NOTIFICACION : ""
```