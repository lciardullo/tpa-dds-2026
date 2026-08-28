```mermaid
erDiagram
    DONANTE {
        uuid donante_id PK
        uuid donante_externo_id UK
        varchar tipo_donante
        varchar categoria_donante
        varchar medio_contacto_tipo
        varchar medio_contacto_valor
        varchar nombre
        int total_donaciones_historicas
        int total_organizaciones_ayudadas
        datetime ultima_actualizacion
        decimal impacto_acumulado
    }

    DONACION_PROCESADA {
        uuid donacion_procesada_id PK
        uuid donacion_id
        uuid donante_id FK
        uuid organizacion_id
        uuid categoria_donacion_id FK
        int cantidad_bienes
        decimal valor_estimado
        varchar estado
        datetime fecha
    }

    METRICA_PERIODO_DONANTE {
        uuid metrica_periodo_id PK
        uuid donante_id FK
        int anio
        int mes
        int cantidad_donaciones
        int cantidad_organizaciones_ayudadas
        int cantidad_categorias_donadas
        int cantidad_bienes_donados
        decimal impacto_generado
    }

    MISION {
        uuid mision_id PK
        varchar nombre
        varchar descripcion
        varchar categoria_donante
        int orden
        int objetivo
        boolean activa
        uuid insignia_id FK, UK
        varchar tipo
    }

    PROGRESO_MISION {
        uuid progreso_mision_id PK
        uuid mision_id FK
        uuid donante_id FK
        int valor_actual
        int objetivo
        varchar estado
        datetime fecha_inicio
        datetime fecha_fin
    }

    CATEGORIA_DONADA_X_PROGRESO {
        uuid progreso_mision_id PK, FK
        varchar categoria_donada PK
    }

    INSIGNIA {
        uuid insignia_id PK
        varchar nombre
        varchar descripcion
        varchar imagen_base_url
    }

    INSIGNIA_OBTENIDA {
        uuid insignia_obtenida_id PK
        uuid insignia_id FK
        uuid donante_id FK
        boolean visible
        datetime fecha_obtencion
    }

    PUBLICACION_INSIGNIA {
        uuid publicacion_insignia_id PK
        uuid insignia_obtenida_id FK
        varchar descripcion
        varchar imagen_generada_url
        varchar red_social
        varchar estado
        datetime fecha_creacion
        datetime fecha_publicacion
    }

    RANKING_DONANTES {
        uuid ranking_id PK
        int anio
        int mes
        datetime fecha_generacion
    }

    POSICION_RANKING {
        uuid posicion_ranking_id PK
        uuid ranking_id FK
        int posicion
        uuid donante_id FK
        varchar nombre_usuario
        int misiones_cumplidas_periodo
        varchar categoria_al_cierre
    }

    DONANTE ||--o{ DONACION_PROCESADA : ""
    DONANTE ||--o{ METRICA_PERIODO_DONANTE : ""
    DONANTE ||--o{ PROGRESO_MISION : ""
    DONANTE ||--o{ INSIGNIA_OBTENIDA : ""
    DONANTE ||--o{ POSICION_RANKING : ""
    MISION ||--o{ PROGRESO_MISION : ""
    MISION |o--|| INSIGNIA : ""
    PROGRESO_MISION ||--o{ CATEGORIA_DONADA_X_PROGRESO : ""
    INSIGNIA ||--o{ INSIGNIA_OBTENIDA : ""
    INSIGNIA_OBTENIDA |o--o| PUBLICACION_INSIGNIA : ""
    RANKING_DONANTES ||--o{ POSICION_RANKING : ""
```
