# Arquitectura y estructura

[Índice](README.md) · [Diagramas](diagramas/README.md)

## Vista general

El repositorio es un proyecto Maven multimódulo con seis aplicaciones Spring Boot y dos bibliotecas compartidas. Docker Compose construye las aplicaciones desde la raíz y conecta los contenedores mediante la red `donnatrack`. No se implementan actualmente un Service Registry ni un API Gateway general.

| Módulo | Responsabilidad | Persistencia propia | Puerto HTTP |
|---|---|---|---|
| `frontend-service` | Portal Thymeleaf, sesión, formularios, mapas, importación CSV y coordinación de APIs. | Sesión en memoria y archivos de imágenes; no tiene base de negocio. | 8085 |
| `auth-service` | Usuarios, contraseñas, roles, permisos, access/refresh tokens y altas de cuentas. | MySQL `donatrack_auth`. | 8084 |
| `donantes-service` | Personas donantes, entidades, necesidades, bienes, segmentos, estados, asignación y cobertura. | MySQL `donatrack_donaciones`. | 8083 |
| `logistica-service` | Camiones, choferes, planificación, rutas, entregas y ubicaciones. | MongoDB `donatrack_logistica`, mediante Morphia. | 8082 |
| `incentivos-service` | Proyección de donantes, donaciones efectivizadas, misiones, insignias, categorías y rankings. | MySQL `donatrack_incentivos`. | 8081 |
| `notificaciones-service` | Recepción durable de avisos y envío por email, SMS o WhatsApp. | MySQL `donatrack_notificaciones`. | 8080 |
| `security-commons` | Validación JWT, autenticación de servicios y cifrado de credenciales de bienvenida. | Ninguna. | No aplica |
| `observability-commons` | Instrumentación de operaciones, contexto de trazas y métricas de negocio/outbox. | Ninguna. | No aplica |

MySQL de Traccar es una **quinta instancia MySQL**, independiente de las cuatro bases de las aplicaciones de negocio.

## Organización de carpetas

```text
.
├── pom.xml                         # Reactor y versiones comunes
├── frontend-service/               # Portal web
├── auth-service/                   # Identidad y acceso
├── donantes-service/               # Donaciones y necesidades
├── logistica-service/              # Rutas y entregas
├── incentivos-service/             # Gamificación
├── notificaciones-service/         # Avisos y canales
├── security-commons/               # Seguridad reutilizable
├── observability-commons/          # Telemetría reutilizable
├── docker-compose.yml             # Despliegue base
├── docker-compose.docker-observability.yml
├── docker-compose.host-metrics.yml
├── infra/                         # Observabilidad e imágenes
├── n8n/                           # Workflow y bootstrap de Discord
├── scripts/                       # Operación y pruebas de integración
├── benchmarks/                    # Mediciones guardadas
├── DiagramaUML/                    # Modelos de entregas anteriores
└── documentacion/                  # Guía actual y diagramas
```

Los servicios siguen, con variaciones de nombres, esta separación:

| Paquete/carpeta | Función |
|---|---|
| `controller` / `controllers` | Recibir HTTP, mapear DTOs y aplicar permisos. |
| `service` / `services` | Coordinar casos de uso y límites transaccionales. |
| `domain` | Entidades, estados, reglas y contratos del dominio. |
| `repositories` / `repository` | Acceso a persistencia; interfaces e implementaciones. |
| `dtos` / `dto` | Contratos de entrada y salida. |
| `event`, `listener`, `integration`, `client` | Publicación, consumo y adaptación de sistemas externos. |
| `config` | Spring, seguridad, mensajería y configuración técnica. |
| `resources/templates`, `static` | Vistas y recursos del frontend. |
| `src/test` | Pruebas unitarias e integraciones. |

La separación es por responsabilidad; el proyecto no aplica una arquitectura hexagonal estricta y uniforme. Algunos adapters están dentro de `domain/adapter` y algunas estrategias construyen sus helpers directamente. Son convenciones existentes, no garantías de aislamiento total.

## Tecnologías versionadas

Java 21 y Spring Boot 4.0.5 se definen en el [POM raíz](../pom.xml). El portal usa Spring MVC, Thymeleaf y WebClient; los servicios SQL usan JPA/Hibernate, Logística usa Morphia/MongoDB y los eventos usan Spring AMQP/RabbitMQ. La consulta GraphQL está en Donantes.

El agente OpenTelemetry es 2.26.0 y su API es 1.60.1. El módulo compartido utiliza la API y no inicia otro SDK. Loki conserva logs, Tempo trazas, Prometheus métricas y Grafana los presenta. Las imágenes y sus versiones exactas se consultan en [Compose](../docker-compose.yml).

## Propiedad de los datos

Auth es dueño de las credenciales; Donantes es dueño del perfil y de los bienes/necesidades; Logística conserva la ejecución física; Incentivos mantiene su vista de actividad; Notificaciones registra lo que debe enviar. No se deben consultar tablas de otro servicio para implementar un caso de negocio.

Las referencias entre dominios viajan por DTOs y eventos. Incentivos conserva una proyección del donante y recibe actualizaciones versionadas. Logística guarda los datos necesarios para materializar rutas, sin convertir sus documentos en el origen de las necesidades.

## Comunicación

El portal usa HTTP para operaciones que necesitan respuesta inmediata. El JWT del usuario se adjunta desde el servidor del portal. Algunos clientes internos usan `X-API-Token` y rol `SERVICE`, sujetos a las reglas del endpoint.

RabbitMQ desacopla la sincronización de perfiles/incentivos, estados de entregas y avisos. El exchange principal se llama `eventos`. Las outboxes guardan trabajo pendiente en la misma persistencia local que la operación que lo origina. Esto permite recuperar publicaciones tras una caída, con posibilidad de duplicados y necesidad de idempotencia.

## Dependencias externas

| Componente | Integración |
|---|---|
| Planificador externo | Solicitud HTTP, `requestId`, consulta de estado y callback hacia Logística. |
| Traccar | Recibe ubicaciones del celular/GPS y reenvía posiciones a Logística. |
| n8n y Discord | Publicación de insignias mediante webhook, automática al obtenerlas y también por solicitud manual. |
| SMTP y Twilio | Envío de email, SMS y WhatsApp según el canal. |
| Geocodificación | El frontend dispone de un proveedor configurable para el mapa público. |
| `imagenes-service` | Nginx sirve archivos permitidos desde un volumen compartido. |

## Fuentes principales

[Compose](../docker-compose.yml), [configuración del portal](../frontend-service/src/main/resources/application.yaml), [configuración de Logística](../logistica-service/src/main/resources/application.yaml), [contrato GraphQL](../donantes-service/src/main/resources/graphql/donaciones.graphqls), [seguridad común](../security-commons/src/main/java/ar/edu/utn/frba/security/SecurityCommons.java).
