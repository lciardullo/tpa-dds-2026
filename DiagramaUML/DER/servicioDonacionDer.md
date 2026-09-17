```mermaid
erDiagram
    DONANTE {
    uuid donante_id PK
    bigint direccion_id FK
    varchar tipo_donante "CHECK: PERSONA | JURIDICA"
    varchar nombre
    datetime ultima_interaccion
    }
    
      DONANTE_PERSONA {
          bigint donante_persona_id PK
          uuid donante_id FK, UK
          varchar nombre
          varchar apellido
          date fecha_nacimiento
          varchar numero_documento UK
          varchar genero
      }
    
      DONANTE_PERSONA_JURIDICA {
          bigint donante_persona_juridica_id PK
          uuid donante_id FK, UK
          bigint rubro_id FK
          varchar razon_social
          varchar tipo_asociacion
      }
    
      RUBRO {
          bigint rubro_id PK
          varchar nombre UK
      }
    
      REPRESENTANTE {
          bigint representante_id PK
          bigint donante_juridico_id FK
          varchar nombre
      }
    
      MEDIO_CONTACTO {
          bigint medio_contacto_id PK
          uuid donante_id FK
          bigint entidad_beneficiaria_id FK
          varchar tipo_medio
          varchar valor
          boolean es_preferido
      }
    
      DIRECCION {
          bigint direccion_id PK
          varchar calle
          varchar numero
          varchar ciudad
          varchar provincia
      }
    
      DONACION {
          bigint donacion_id PK
          uuid donante_id FK
          varchar descripcion
      }
    
      BIEN_DONADO {
          bigint bien_donado_id PK
          bigint donacion_id FK
          bigint donacion_segmentada_id FK
          bigint subcategoria_id FK
          bigint pesoKg
          bigint volumenM3
          varchar descripcion
          decimal cantidad
          varchar foto_url
          date fecha_vencimiento
          varchar estado_articulo
          varchar unidad_medida
      }
    
      DONACION_SEGMENTADA {
          bigint donacion_segmentada_id PK
          bigint donacion_id FK
          bigint subcategoria_id FK
          bigint entidad_beneficiaria_id FK
          decimal cantidad_total
          decimal peso_kg_total
          decimal volumen_m3_total
          boolean ranking_generado
          datetime fecha_asignacion
      }

      RESULTADO_ASIGNACION {
          bigint resultado_asignacion_id PK
          bigint donacion_segmentada_id FK
          bigint entidad_beneficiaria_id FK
          decimal puntuacion
      }
    
      HISTORIAL_ESTADO_DONACION {
          bigint historial_estado_id PK
          bigint donacion_segmentada_id FK
          datetime fecha_hora
          varchar estado_donacion
          varchar justificacion
      }
    
      CATEGORIA {
          bigint categoria_id PK
          varchar nombre UK
          boolean requiere_estado
          boolean requiere_fecha_vencimiento
      }
    
      SUBCATEGORIA {
          bigint subcategoria_id PK
          bigint categoria_id FK
          varchar nombre
      }
    
      ENTIDAD_BENEFICIARIA {
          bigint entidad_beneficiaria_id PK
          bigint direccion_id FK
          varchar razon_social
      }
    
      NECESIDAD {
          bigint necesidad_id PK
          bigint entidad_beneficiaria_id FK
          bigint subcategoria_id FK
          varchar tipo_necesidad "CHECK: RECURRENTE | EXTRAORDINARIA"
          varchar descripcion
          decimal cantidad_requerida
          decimal cantidad_recibida
          varchar frecuencia
      }
    
      DONANTE ||--o| DONANTE_PERSONA : ""
      DONANTE ||--o| DONANTE_PERSONA_JURIDICA : ""
    
      RUBRO o|--o{ DONANTE_PERSONA_JURIDICA : ""
      DONANTE_PERSONA_JURIDICA ||--o{ REPRESENTANTE : ""
    
      DIRECCION o|--o{ DONANTE : ""
      DONANTE ||--|{ MEDIO_CONTACTO : "contactos"
    
      DONANTE ||--o{ DONACION : ""
      DONACION ||--|{ BIEN_DONADO : ""
      DONACION ||--o{ DONACION_SEGMENTADA : ""
      DONACION_SEGMENTADA ||--|{ BIEN_DONADO : "agrupa"

      CATEGORIA ||--o{ SUBCATEGORIA : ""
      SUBCATEGORIA ||--o{ BIEN_DONADO : ""
      SUBCATEGORIA ||--o{ DONACION_SEGMENTADA : ""
    
      DIRECCION o|--o{ ENTIDAD_BENEFICIARIA : ""
      ENTIDAD_BENEFICIARIA ||--o{ MEDIO_CONTACTO : "contactos"
    
      ENTIDAD_BENEFICIARIA o|--o{ DONACION_SEGMENTADA : ""
      DONACION_SEGMENTADA ||--|{ HISTORIAL_ESTADO_DONACION : ""
      DONACION_SEGMENTADA ||--o{ RESULTADO_ASIGNACION : ""
      ENTIDAD_BENEFICIARIA ||--o{ RESULTADO_ASIGNACION : ""
    
      ENTIDAD_BENEFICIARIA ||--o{ NECESIDAD : ""
      SUBCATEGORIA ||--o{ NECESIDAD : ""
```
