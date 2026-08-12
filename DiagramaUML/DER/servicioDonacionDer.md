```mermaid
erDiagram
    DONANTE {
    uuid donante_id PK
    uuid direccion_id FK
    varchar tipo_donante
    varchar nombre
    datetime ultima_interaccion
    }
    
      DONANTE_PERSONA {
          uuid donante_id PK, FK
          varchar nombre
          varchar apellido
          date fecha_nacimiento
          varchar numero_documento UK
          varchar genero
      }
    
      DONANTE_PERSONA_JURIDICA {
          uuid donante_id PK, FK
          uuid rubro_id FK
          varchar razon_social
          varchar tipo_asociacion
      }
    
      RUBRO {
          uuid rubro_id PK
          varchar nombre UK
      }
    
      REPRESENTANTE {
          uuid representante_id PK
          uuid donante_juridico_id FK
          varchar nombre
      }
    
      MEDIO_CONTACTO_DONANTE {
          uuid medio_contacto_donante_id PK
          uuid donante_id FK
          varchar tipo_medio
          varchar valor
          boolean es_preferido
      }
    
      DIRECCION {
          uuid direccion_id PK
          varchar calle
          varchar numero
          varchar ciudad
          varchar provincia
      }
    
      DONACION {
          uuid donacion_id PK
          uuid donante_id FK
          varchar descripcion
          datetime fecha_creacion
      }
    
      BIEN_DONADO {
          uuid bien_donado_id PK
          uuid donacion_id FK
          uuid subcategoria_id FK
          varchar descripcion
          decimal cantidad
          varchar foto_url
          date fecha_vencimiento
          varchar estado_articulo
          varchar unidad_medida
      }
    
      DONACION_SEGMENTADA {
          uuid donacion_segmentada_id PK
          uuid donacion_id FK
          uuid entidad_beneficiaria_id FK
          uuid subcategoria_id FK
          varchar descripcion
          decimal cantidad
          varchar foto_url
          date fecha_vencimiento
          varchar estado_articulo
          varchar unidad_medida
          varchar estado_actual
          datetime fecha_asignacion
      }
    
      HISTORIAL_ESTADO_DONACION {
          uuid historial_estado_id PK
          uuid donacion_segmentada_id FK
          datetime fecha_hora
          varchar estado_donacion
          varchar justificacion
      }
    
      CATEGORIA {
          uuid categoria_id PK
          varchar nombre UK
          boolean requiere_estado
          boolean requiere_fecha_vencimiento
      }
    
      SUBCATEGORIA {
          uuid subcategoria_id PK
          uuid categoria_id FK
          varchar nombre
      }
    
      ENTIDAD_BENEFICIARIA {
          uuid entidad_beneficiaria_id PK
          uuid direccion_id FK
          varchar razon_social
      }
    
      MEDIO_CONTACTO_ENTIDAD {
          uuid medio_contacto_entidad_id PK
          uuid entidad_beneficiaria_id FK
          varchar tipo_medio
          varchar valor
      }
    
      NECESIDAD {
          uuid necesidad_id PK
          uuid entidad_beneficiaria_id FK
          uuid subcategoria_id FK
          varchar tipo_necesidad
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
      DONANTE ||--|{ MEDIO_CONTACTO_DONANTE : ""
    
      DONANTE ||--o{ DONACION : ""
      DONACION ||--|{ BIEN_DONADO : ""
      DONACION ||--o{ DONACION_SEGMENTADA : ""
    
      CATEGORIA ||--o{ SUBCATEGORIA : ""
      SUBCATEGORIA ||--o{ BIEN_DONADO : ""
      SUBCATEGORIA ||--o{ DONACION_SEGMENTADA : ""
    
      DIRECCION o|--o{ ENTIDAD_BENEFICIARIA : ""
      ENTIDAD_BENEFICIARIA ||--|{ MEDIO_CONTACTO_ENTIDAD : ""
    
      ENTIDAD_BENEFICIARIA o|--o{ DONACION_SEGMENTADA : ""
      DONACION_SEGMENTADA ||--|{ HISTORIAL_ESTADO_DONACION : ""
    
      ENTIDAD_BENEFICIARIA ||--o{ NECESIDAD : ""
      SUBCATEGORIA ||--o{ NECESIDAD : ""
```