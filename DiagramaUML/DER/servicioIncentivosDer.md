```mermaid
erDiagram
    DONANTE {
        bigint donante_id_interno PK
        bigint donante_id UK
        varchar tipo_donante
        varchar categoria_actual
        varchar tipo
        varchar valor
        varchar nombre
        int total_donaciones_historicas
        int total_organizaciones_ayudadas
        int total_misiones_cumplidas
        decimal impacto_acumulado
        datetime ultima_actualizacion
    }

    DONACION_PROCESADA {
        bigint id PK
        bigint donacion_id_externa
        bigint donante_id_interno FK
        bigint donante_id_externo
        bigint organizacion_id_externa
        varchar categoria_donacion
        int cantidad_bienes
        decimal valor_estimado
        varchar estado
        datetime fecha_donacion
    }

    METRICA_PERIODO_DONANTE {
        bigint id PK
        bigint donante_id FK
        int periodo_anio
        int periodo_mes
        date periodo_fecha_inicio
        date periodo_fecha_fin
        int cantidad_donaciones
        int cantidad_organizaciones_ayudadas
        int cantidad_categorias_donadas
        int cantidad_bienes_donados
        decimal impacto_generado
    }

    MISION {
        bigint id PK
        varchar tipo_mision
        varchar nombre
        text descripcion
        varchar categoria_donante
        int orden
        int objetivo
        boolean activa
        bigint insignia_id FK, UK
    }

    PROGRESO_MISION {
        bigint id PK
        bigint mision_id FK
        bigint donante_id FK
        int valor_actual
        int objetivo
        varchar estado
        datetime fecha_inicio
        datetime fecha_completada
        datetime ultima_actualizacion
    }

    CATEGORIA_DONADA_PROGRESO_MISION {
        bigint progreso_mision_id FK
        varchar categoria_donada
    }

    INSIGNIA {
        bigint id PK
        varchar nombre
        text descripcion
        varchar imagen_base_url
    }

    INSIGNIA_OBTENIDA {
        bigint id PK
        bigint insignia_id FK
        bigint donante_id FK
        boolean visible
        datetime fecha_obtencion
    }

    PUBLICACION_INSIGNIA {
        bigint id PK
        bigint insignia_obtenida_id FK
        text texto_descriptivo
        varchar imagen_generada_url
        varchar red_social
        varchar estado
        datetime fecha_creacion
        datetime fecha_publicacion
    }

    RANKING_DONANTES {
        bigint id PK
        int periodo_anio
        int periodo_mes
        date periodo_fecha_inicio
        date periodo_fecha_fin
        datetime fecha_generacion
    }

    POSICION_RANKING {
        bigint id PK
        bigint ranking_id FK
        int posicion
        bigint donante_id FK
        varchar nombre_usuario
        int misiones_cumplidas_en_periodo
        varchar categoria_al_cierre
    }

    DONANTE ||--o{ DONACION_PROCESADA : ""
    DONANTE ||--o{ METRICA_PERIODO_DONANTE : ""
    DONANTE ||--o{ PROGRESO_MISION : ""
    DONANTE ||--o{ INSIGNIA_OBTENIDA : ""
    MISION ||--o{ PROGRESO_MISION : ""
    INSIGNIA ||--o| MISION : ""
    INSIGNIA ||--o{ INSIGNIA_OBTENIDA : ""
    INSIGNIA_OBTENIDA ||--o{ PUBLICACION_INSIGNIA : ""
    PROGRESO_MISION ||--o{ CATEGORIA_DONADA_PROGRESO_MISION : ""
    RANKING_DONANTES ||--o{ POSICION_RANKING : ""
    DONANTE ||--o{ POSICION_RANKING : ""
```
