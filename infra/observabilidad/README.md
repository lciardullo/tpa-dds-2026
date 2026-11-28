# Observabilidad de DonaTrack

## Señales y componentes

- Los seis servicios Java usan el agente OpenTelemetry 2.26.0 y la API 1.60.1 alineada por BOM.
- `observability-commons` aporta spans de negocio, logs de operaciones y métricas. No inicia otro SDK.
- Java envía logs, métricas y trazas por OTLP al Collector.
- El Collector envía logs a Loki, trazas a Tempo y expone métricas para Prometheus.
- El Collector consulta MySQL (las cinco instancias) y MongoDB; el overlay Docker agrega recursos de contenedores.
- Alloy recoge los logs de infraestructura mediante la API Docker. Excluye los seis servicios Java para evitar duplicados.
- `docker-state` consulta todo el inventario, incluidos contenedores detenidos, y ofrece un proxy interno GET con rutas permitidas, limitado al proyecto.
- RabbitMQ expone métricas mediante `rabbitmq_prometheus`.
- El overlay opcional `docker-compose.host-metrics.yml` agrega node_exporter para un host Linux.

## Arranque y acceso

```powershell
docker compose up -d --build
```

Grafana: <http://localhost:3000>. Credenciales iniciales configurables con
`GRAFANA_ADMIN_USER` y `GRAFANA_ADMIN_PASSWORD` antes del primer arranque.
Prometheus: <http://localhost:9090>. Las fuentes y seis tableros de la carpeta
**DonaTrack** se aprovisionan desde archivos. Las alertas se evalúan en Prometheus;
no se envían correos ni mensajes externos sin configurar un canal de notificación.

Desde **DonaTrack · Infraestructura** se puede abrir **Contenedores** o **Bases de datos** conservando el rango de tiempo.

- **Contenedores** permite seleccionar uno o varios contenedores y ver estado, healthcheck, CPU, memoria, red y reinicios. Requiere el overlay de observabilidad Docker.
- **Bases de datos** permite seleccionar instancias por nombre de servicio, por ejemplo `mysql-auth`, `mysql-traccar` o `mongo-logistica`. Muestra consultas y conexiones de MySQL, y operaciones y almacenamiento de MongoDB.

Si el stack ya estaba levantado, ejecutar `docker compose restart prometheus otel-collector`
para cargar la etiqueta de instancia y la métrica de consultas MySQL. Los filtros
de bases de datos se llenan con las muestras recolectadas desde ese reinicio.

El Compose base no monta el socket ni el filesystem raíz del host. Para habilitar la recolección Docker después de autorizar ese acceso:

```powershell
docker compose -f docker-compose.yml -f docker-compose.docker-observability.yml up -d --build
```

Los componentes de recolección Docker necesitan autorización para acceder al socket
del daemon. El único contenedor que lo monta es `docker-state`. La API que publica
solo permite GET de inventario, estadísticas, logs y eventos de contenedores;
el stream `/events` fuerza filtros por tipo contenedor y por proyecto, conserva
los filtros de acciones y no corta la conexión cuando queda inactiva. Rechaza escrituras y otras rutas,
elimina Env/comandos/montajes del inspect y filtra contenedores por proyecto.
Montar un socket con `:ro` no restringe por sí mismo las operaciones de la API:
el control lo implementa el proxy. El proceso que monta el socket sigue teniendo
un privilegio sensible y debe considerarse de confianza. No publica puertos al host.

`COMPOSE_PROJECT_NAME` debe coincidir con el proyecto de Compose. El valor por defecto
de la configuración es `2026-tpa-mi-no-grupo-23-1`; establecerlo explícitamente si
se despliega en otra carpeta o con otro nombre de proyecto.

Sin activar la recolección Docker, se pueden levantar las fuentes y aplicaciones
sin ese acceso. Los logs Java, sus trazas y las métricas de bases siguen funcionando.
Las series de contenedores y los logs de infraestructura aparecerán después de
activar `docker-state` y Alloy.

Para métricas del host Linux, además de los contenedores:

```powershell
docker compose -f docker-compose.yml -f docker-compose.host-metrics.yml up -d
```

Ese overlay requiere acceso de lectura al filesystem y PID namespace del host.
En Docker Desktop las métricas corresponden a la VM Linux de Docker, no al Windows
físico. Los recursos de contenedores se obtienen por la API Docker en ambos casos.

## Instrumentación y correlación

El aspecto compartido cubre servicios, controllers REST, clientes HTTP explícitos,
publishers/listeners y el proveedor de autenticación del frontend. Registra inicio,
resultado y duración. Distingue rechazo de negocio y fallo técnico; no modifica el
resultado ni consume excepciones. Nunca serializa argumentos ni respuestas completas.
Solo agrega identificadores escalares permitidos. Las métricas usan operación y
resultado como etiquetas, nunca usuarios, donaciones o UUID individuales.

El agente instrumenta los saltos HTTP, RabbitMQ, JDBC y MongoDB. Los logs llevan
trace_id/span_id y los identificadores permitidos del MDC, que se restaura al salir.
Los dos antiguos System.out operativos se reemplazaron por SLF4J. Hibernate no
imprime SQL a stdout: las consultas se inspeccionan en las trazas, con sanitización
de JDBC habilitada.

- **Login:** `AuthServiceAuthenticationProvider.authenticate` mide todo el login
  del frontend. `AuthController.login` y `LoginService` separan el trabajo de auth.
  Los resultados incluyen success/rejected/error; ver p50, p95 y p99.
- **Donaciones y altas:** los métodos de negocio de donaciones, asignaciones,
  usuarios, choferes, camiones, entidades e incentivos generan spans identificables.
- **Insignias:** la recepción del evento, evaluación de misiones y publicación
  generan spans y logs. La llamada a n8n incluye el tiempo hasta la confirmación.
- **Importación:** guarda el contexto en el estado de la sesión, conserva import_id
  entre pedidos, mide lotes y las etapas de validación, perfiles y cuentas. Registra
  filas procesadas/fallidas y duración total hasta la finalización. Al caducar la
  sesión se descarta su contexto; el trabajo mantiene el comportamiento previo.
- **Outboxes:** persisten traceParent y lo restauran antes de publicar. También
  conservan contexto hasta el envío diferido de las notificaciones. Las filas
  anteriores sin contexto siguen siendo procesables.
- **Planificación:** persiste el contexto junto al requestId. Las consultas de
  estado y el procesamiento por callback recuperan ese contexto y enlazan la traza
  entrante. La duración total va desde el alta de la solicitud hasta procesar su
  resultado. Las etapas se cierran normalmente, sin dejar spans abiertos durante
  minutos.
- **Externos:** se observa nuestra llamada y la espera del resultado. No se ven
  spans internos de n8n, Discord o el planificador si esos sistemas no los emiten.

Hibernate actualiza las columnas nuevas de las outboxes JPA; Morphia guarda los campos
opcionales de Mongo. No se cambian payloads de eventos ni las garantías de entrega.
Las outboxes publican sus pendientes, edad y máximo de reintentos. La edad de filas
JPA antiguas sin creado_en usa proximo_intento como aproximación.

## Consultas útiles

PromQL:

```promql
histogram_quantile(0.95, sum by (le, outcome) (
  rate(donatrack_operation_duration_seconds_bucket{
    operation="AuthServiceAuthenticationProvider.authenticate"}[5m])
))
donatrack_outbox_pending
donatrack_outbox_oldest_age_seconds
donatrack_container_state{state="running"}
donatrack_container_health{health="unhealthy"}
```

LogQL:

```logql
{service_name="frontend-service"}
{service_namespace="donatrack"} | trace_id="<trace-id>"
{service_name="logistica-service"} |= "requestId="
```

TraceQL:

```traceql
{ resource.service.name = "frontend-service" }
{ span.business.operation = "PlanificadorRutasClient.solicitarPlanificacion" }
```

Logs y trazas se enlazan por trace_id. Los identificadores de negocio quedan en
atributos de spans/logs; no se agregan como etiquetas indexadas de Loki.

## Persistencia y límites

Loki, Tempo y Prometheus retienen aproximadamente siete días. El Collector usa
colas persistentes de hasta 5000 lotes por exporter con reintentos mientras haya
espacio. `otel-storage-init` solo asigna permisos al volumen del Collector al arrancar.
Alloy persiste posiciones de lectura y reintenta envíos. Docker rota archivos de
logs en 5 archivos de 50 MB por contenedor. Ningún buffer es ilimitado: caídas largas,
rotación, discos llenos o una caída de Java antes de exportar pueden perder registros.
No es un sistema de auditoría con garantía de entrega exactamente una vez.

Los agentes Java muestrean en origen el 5 % de las trazas iniciadas por sondeos
de outbox y, por defecto, el 100 % de las demás trazas nuevas. El porcentaje de
esas otras trazas se configura con `OTEL_TRACES_SAMPLER_ARG`. Los spans que
continúan una traza respetan la decisión de su padre. De las trazas recibidas,
el Collector exporta a Tempo solo las que tienen algún span con estado `ERROR`
o cuya duración total supera los 300 ms.
Los receptores MySQL usan las credenciales privadas ya presentes en Compose. MongoDB usa una cuenta dedicada clusterMonitor, más indexStats en dos colecciones internas; no puede leer ni escribir documentos. El init mongo-monitor.js configura esa cuenta en volúmenes nuevos. Para un volumen Mongo existente, ejecutar el mismo archivo autenticado como administrador después de montar el archivo. MONGO_MONITOR_USERNAME y MONGO_MONITOR_PASSWORD permiten cambiar sus credenciales; en local la contraseña usa como fallback la existente de MongoDB.
En un servidor de producción se deben sustituir por cuentas dedicadas de monitoreo
con permisos de lectura suficientes. No habilitamos captura de parámetros SQL,
bodies HTTP, contraseñas ni credenciales del CSV.

`docker compose down` conserva los datos. `down -v` y el script de reinicio de datos
eliminan también los volúmenes de observabilidad.

## Verificación

```powershell
.\mvnw.cmd -B --no-transfer-progress verify
.\scripts\verificar-observabilidad.ps1
# Cuando esté autorizada y activa la recolección Docker:
.\scripts\verificar-observabilidad.ps1 -RequireDockerMetrics
```

La prueba adicional scripts/probar-cola-observabilidad.ps1 recrea un Collector aislado con backends inicialmente inaccesibles y comprueba la recuperación real de logs y trazas desde el volumen persistente. Elimina únicamente sus contenedores y volumen temporales.

Las pruebas cubren propagación y restauración de contexto, filas antiguas, errores
sin cuerpos sensibles, respuestas 5xx y persistencia JPA. Definir TEST_MONGO_URI
habilita las pruebas contra una base Mongo temporal y aislada. El test de importación
comprueba que los lotes mantienen el mismo contexto.

El proxy se prueba sin acceso al daemon:

```powershell
docker run --rm --mount "type=bind,source=${PWD}/infra/observabilidad/docker-state,target=/app,readonly" -w /app -e PYTHONDONTWRITEBYTECODE=1 python:3.13-alpine python -m unittest -v
```

`scripts/probar-trazas.ps1` prepara y ejecuta `scripts/ObservabilidadRabbitJdbcSmoke.java` con el agente activo:
usa una cola exclusiva y autoeliminada, comprueba traceparent y el contexto del
consumidor y ejecuta SELECT 1. No publica en colas de negocio ni envía notificaciones.

