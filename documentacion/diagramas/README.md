# Diagramas del sistema

[Índice de documentación](../README.md)

Los diagramas describen el código y Compose revisados el 21/11/2026. Las vistas de datos son conceptuales, no un DDL ni un DER físico exhaustivo. Las relaciones entre servicios representan contratos; no son claves foráneas entre sus bases.

## Vistas interactivas

| HTML autónomo | Fuente editable |
|---|---|
| [Servicios y eventos](servicios.html) | [Arquitectura JSON](servicios.architecture.json) |
| [Confirmación de entrega](entrega.html) | [Secuencia JSON](entrega.sequence.json) |

La vista de servicios simplifica las conexiones para explicar responsabilidades. El mapa siguiente muestra conexiones adicionales del portal, GPS, imágenes y observabilidad. Los controles fijos del visor están en inglés; el contenido del proyecto está en español.

## 1. Componentes y propiedad de datos

```mermaid
flowchart TB
  U[Personas usuarias] -->|HTTP / sesión| F[Frontend :8085]
  F -->|Login y renovación| A[Auth :8084]
  F -->|REST y JWT| D[Donantes :8083]
  F -->|REST y JWT| L[Logística :8082]
  F -->|REST y JWT| I[Incentivos :8081]
  F -->|REST y JWT| N[Notificaciones :8080]
  A --> MA[(MySQL Auth)]
  D --> MD[(MySQL Donaciones)]
  I --> MI[(MySQL Incentivos)]
  N --> MN[(MySQL Notificaciones)]
  L --> MO[(MongoDB Logística)]
  L -->|Consulta de donaciones asignadas| D
  D -->|Outboxes de perfiles, actividad y avisos| R[RabbitMQ]
  L -->|Estados y avisos logísticos| R
  R -->|Estados versionados| D
  R -->|Perfiles y actividad| I
  I -->|Outbox de logros| R
  R -->|Avisos| N
  L -->|Solicitud y consulta de estado| P[Planificador externo]
  P -->|Callback| L
  GPS[Traccar Client] --> T[Traccar]
  T --> MT[(MySQL Traccar)]
  T -->|HTTP con credencial interna| L
  I -->|Publicación explícita| W[n8n]
  W --> DC[Discord]
  N --> CAN[SMTP / Twilio]
  F --> IMG[Volumen de imágenes]
  IMG --> NG[Nginx de imágenes]
```

Los exporters/Collector acceden a las bases para monitoreo, no para ejecutar negocio. El diagrama de observabilidad está en [su guía](../06-observabilidad.md).

## 2. Inicio de sesión

```mermaid
sequenceDiagram
  actor U as Usuario
  participant F as Portal
  participant A as Auth
  participant DB as MySQL Auth
  participant B as Backend de negocio
  U->>F: POST login + CSRF
  F->>A: Credenciales
  A->>DB: Buscar cuenta y verificar BCrypt
  A-->>F: Access token + refresh token
  F-->>U: Cookie de sesión y panel del rol
  U->>F: Acción del portal
  opt Access token próximo a vencer
    F->>A: Renovar con refresh token
    A-->>F: Tokens rotados
  end
  F->>B: HTTP con bearer del usuario
  B->>B: Verificar JWT, permisos y alcance
  B-->>F: Resultado autorizado
  F-->>U: Vista o respuesta
```

## 3. Confirmación y eventos posteriores

```mermaid
sequenceDiagram
  actor E as Entidad beneficiaria
  participant F as Portal
  participant L as Logística
  participant M as MongoDB
  participant R as RabbitMQ
  participant D as Donantes
  participant S as MySQL Donaciones
  participant I as Incentivos
  participant N as Notificaciones
  E->>F: Confirmar recepción y fotos
  F->>L: Acción autorizada
  L->>M: Guardar entrega y estado pendiente
  L-->>F: Respuesta
  Note over L,R: Dispatcher posterior; la publicación puede reintentarse
  L->>R: Estado con eventoId, versión y contexto
  R-->>L: Confirmación de publicación
  L->>M: Marcar pendiente enviado
  R->>D: Consumir estado
  D->>S: Bloquear segmento y validar versión
  D->>S: Estado + cobertura + outboxes en transacción local
  D->>R: Publicaciones posteriores desde outboxes
  R->>I: Donación efectivizada
  R->>N: Aviso correspondiente
  I->>I: Actualizar progreso, insignias y categoría
  N->>N: Guardar envío y despachar por canal
```

El orden relativo de todos los consumidores no está garantizado por este dibujo. Es una secuencia explicativa: la respuesta HTTP y las publicaciones diferidas pueden observarse con tiempos distintos.

## 4. Planificación externa

```mermaid
sequenceDiagram
  actor A as Administración
  participant L as Logística
  participant D as Donantes
  participant P as Planificador externo
  participant M as MongoDB
  A->>L: Solicitar planificación
  L->>D: Consultar segmentos asignados
  D-->>L: Datos de entregas
  L->>P: Solicitud adaptada y URL de callback
  P-->>L: Identificador de solicitud
  L->>M: Guardar pendiente y contexto de traza
  L-->>A: Solicitud registrada
  alt Llega callback
    P->>L: Resultado / estado
  else Se consulta el estado
    L->>P: Consultar por requestId
    P-->>L: Resultado / pendiente / fallo
  end
  L->>M: Tomar solicitud para procesar
  L->>L: Adaptar y materializar rutas
  L->>M: Persistir resultado y finalizar pendiente
```

La toma se libera si falla el procesamiento para permitir un reintento. El proveedor no se modela como parte de la misma transacción ni de nuestra implementación interna.

## 5. Modelo conceptual de Donantes

```mermaid
classDiagram
  Donante <|-- DonantePersona
  Donante <|-- DonantePersonaJuridica
  Donante "1" --> "0..*" Donacion : aporta
  Donacion "1" --> "1..*" BienDonado : contiene
  Donacion "1" --> "1..*" DonacionSegmentada : se segmenta
  DonacionSegmentada --> SubCategoria
  SubCategoria --> Categoria
  DonacionSegmentada --> EstadoDonacion : estado actual
  DonacionSegmentada --> HistorialDeEstado : conserva
  EntidadBeneficiaria "1" --> "0..*" Necesidad : declara
  Necesidad --> SubCategoria
  DonacionSegmentada --> Necesidad : asignación opcional
  DonacionSegmentada --> EntidadBeneficiaria : destino opcional
  class DonacionSegmentada {
    cantidadTotal
    cantidadImputada
    fechaRecepcionImputada
    ultimaVersionLogistica
    entregaIncentivada
  }
  class Necesidad {
    tipoNecesidad
    cantRequerida
    cantRecibida
    frecuencia
    inicioPeriodo
    proximaRenovacion
  }
```

Las cardinalidades se refieren al flujo de negocio válido, no a todos los estados transitorios de construcción de objetos.

## 6. Agregados logísticos y referencias entre dominios

```mermaid
classDiagram
  RutaPlanificada --> Camion
  RutaPlanificada --> Chofer
  RutaPlanificada --> Entrega : recorrido
  Entrega --> CambioEstadoDonacion : estadosPendientes
  Entrega --> RevisionRecepcion
  Camion --> UbicacionCamion : seguimiento
  SolicitudPlanificacionPendiente --> ResultadoPlanificacion : se materializa
  Entrega ..> DonacionSegmentada : referencia por identificador
  class Entrega {
    id
    idDonacionSegmentada
    estado
    revision
    fotos
    fotosPublicas
    recepcionConfirmada
  }
  class CambioEstadoDonacion {
    eventoId
    segmentoId
    version
    traceParent
  }
  class SolicitudPlanificacionPendiente {
    requestId
    traceParent
  }
```

La relación entre solicitud y resultado es de ciclo de procesamiento; no implica una referencia física persistida de esa forma. `DonacionSegmentada` pertenece a Donantes y no se almacena como su entidad JPA dentro de MongoDB.

## 7. Ciclo de una donación segmentada

Vista resumida de las transiciones del camino principal y los casos de revisión. Las clases de estado y los casos de uso siguen siendo la referencia para las precondiciones y las transiciones adicionales.

```mermaid
stateDiagram-v2
  [*] --> EnDeposito
  state "En Depósito" as EnDeposito
  state "Lista Para Entregar" as Lista
  state "En Traslado" as Traslado
  state "Entrega Fallida" as Fallida
  state "En Revisión" as Revision
  EnDeposito --> Asignada: Elegir necesidad
  EnDeposito --> Vencida: Vencimiento
  Asignada --> Lista: Preparar entrega
  Lista --> Traslado: Iniciar recorrido
  Traslado --> Entregada: Entrega exitosa
  Traslado --> Fallida: Incidente
  Fallida --> EnDeposito: Regreso al depósito
  Entregada --> Revision: Reclamo o revisión
  Revision --> Entregada: Confirmar resolución
  Revision --> EnDeposito: Resolver devolución
  Revision --> Asignada: Resolver reasignación
```

Logística tiene otro modelo: rutas `PENDIENTE → EN_CURSO → FINALIZADA` y entregas con estados `PENDIENTE`, `EN_RUTA`, `EN_REVISION`, `EN_DEPOSITO`, `NO_RECIBIDA`, `ENTREGADA`, `FALLIDA`, `REPLANIFICABLE`. No intercambiar esos valores con los nombres de las clases de estado de Donantes.

## 8. Despliegue actual en un host

```mermaid
flowchart TB
  PC[PC del operador] -->|SSH y túneles locales| SSH[Host / VPS]
  MOV[Traccar Client] -->|Puerto de recepción accesible| TR
  EXT[Planificador externo] -->|Callback si URL alcanzable| LG
  subgraph HOST[Host con Docker Compose]
    subgraph RED[Red donnatrack]
      FE[Frontend :8085]
      APIS[Auth, Donantes, Incentivos, Notificaciones]
      LG[Logística]
      SQL[(Cuatro MySQL de aplicaciones)]
      MG[(MongoDB)]
      MQ[RabbitMQ]
      TR[Traccar + MySQL propio]
      N8[n8n]
      IM[Nginx de imágenes]
      COL[Collector]
      SIG[Loki + Tempo + Prometheus]
      G[Grafana]
    end
    V[Volúmenes persistentes]
  end
  SSH -->|8085| FE
  SSH -->|3000 loopback| G
  FE --> APIS
  FE --> LG
  APIS --> SQL
  LG --> MG
  APIS --> MQ
  LG --> MQ
  APIS --> COL
  FE --> COL
  LG --> COL
  COL --> SIG
  G --> SIG
  SQL --> V
  MG --> V
  MQ --> V
  SIG --> V
  TR --> V
  N8 --> V
  IM --> V
```

El diagrama no declara TLS, balanceador, alta disponibilidad ni réplica de bases: no están aportados por este Compose. Para acceso público debe configurarse el punto de entrada del servidor. Los puertos de desarrollo publicados deben revisarse en el VPS. Las conexiones de volúmenes son una simplificación del almacenamiento y no un único volumen común a todas las bases.

## Editar y regenerar

Los bloques Mermaid se editan junto a su explicación. Para los HTML, editar el JSON y utilizar la skill Archify instalada:

```text
node <ARCHIFY>/bin/archify.mjs validate architecture documentacion/diagramas/servicios.architecture.json --quality showcase --json
node <ARCHIFY>/bin/archify.mjs deliver architecture documentacion/diagramas/servicios.architecture.json documentacion/diagramas/servicios.html --quality showcase --json
node <ARCHIFY>/bin/archify.mjs validate sequence documentacion/diagramas/entrega.sequence.json --quality showcase --json
node <ARCHIFY>/bin/archify.mjs deliver sequence documentacion/diagramas/entrega.sequence.json documentacion/diagramas/entrega.html --quality showcase --json
```

`<ARCHIFY>` es la ruta local a la herramienta, no una dependencia necesaria para abrir los HTML ya generados. Los comprobantes y el alcance de la revisión visual están en [VALIDACION.md](VALIDACION.md).
