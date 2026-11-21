# Observabilidad y uso de Grafana

[Índice](README.md) · [Guía técnica detallada](../infra/observabilidad/README.md)

## Recorrido de las señales

```mermaid
flowchart LR
  J[Seis servicios Java + agente OpenTelemetry] -->|OTLP| C[OpenTelemetry Collector]
  DB[MySQL y MongoDB] -->|Métricas consultadas| C
  D[API Docker mediante proxy opcional] -->|Recursos| C
  D -->|Logs de infraestructura| A[Alloy opcional]
  C -->|Logs| L[Loki]
  C -->|Trazas| T[Tempo]
  C -->|Endpoint de métricas| P[Prometheus]
  A --> L
  R[RabbitMQ] -->|Endpoint de métricas| P
  H[node_exporter opcional] --> P
  L --> G[Grafana]
  T --> G
  P --> G
```

El diagrama representa el flujo de datos; Prometheus realiza el scrape de los endpoints. El Collector conserva colas persistentes de envío de logs/trazas y Alloy sus posiciones de lectura. El módulo Java agrega spans de negocio y métricas, sin iniciar un segundo SDK.

## Qué muestra cada dashboard

En **Dashboards → DonaTrack**:

| Dashboard | Preguntas que ayuda a responder |
|---|---|
| Servicios | ¿Subieron los errores? ¿Qué servicio responde lento? ¿Hay presión de memoria Java o GC? ¿Cuánto tardan las consultas? |
| Negocio y login | ¿Cuánto tarda el login? ¿Se están procesando altas/donaciones? ¿En qué etapa se demora el CSV? ¿Hay reintentos? |
| Planificación | ¿Cuántas solicitudes esperan? ¿Cuánto demora el externo? ¿Falló la materialización? ¿Quedaron estados por sincronizar? |
| Infraestructura | ¿Qué contenedor está detenido o unhealthy? ¿Cómo están CPU/memoria? ¿Se acumulan mensajes, outboxes o buffers? |

El Compose base ofrece señales Java, bases y broker. Recursos/estado/logs Docker requieren el overlay de Docker; métricas del host requieren el overlay del host. Un panel vacío no confirma por sí solo que el sistema esté caído: puede no haber actividad en la ventana o no estar habilitada esa fuente.

## Primera revisión práctica

1. Elegir “Últimos 15 minutos” y actualización cada 30 segundos, o el intervalo configurado de recolección.
2. Iniciar sesión y consultar el panel; observar login y solicitudes HTTP.
3. Crear una donación con datos de prueba.
4. Buscar su operación en Tempo y sus logs en Loki.
5. Ejecutar una planificación y revisar su dashboard específico.

Los valores son del entorno conectado a las fuentes de Grafana. No mezclar una aplicación local con un Grafana que consulta el Collector de otro servidor.

## Buscar una traza de donación

En **Explore**, elegir **Tempo**, cambiar al editor TraceQL y ejecutar:

```traceql
{ resource.service.name = "donantes-service" && name = "DonacionController.create" }
```

Abrir un resultado permite ver la línea de tiempo. Cada span representa una operación instrumentada; expandirlo muestra atributos, duración y error. La traza puede comenzar en el frontend y contener el salto HTTP hacia Donantes y sus consultas SQL.

Si no hay resultados, ampliar la ventana, generar más actividad y revisar el muestreo configurado. Una solicitud puede no conservar su traza si no fue seleccionada. Probar primero:

```traceql
{ resource.service.name = "donantes-service" }
```

Crear, asignar y confirmar una donación son acciones distintas y pueden tener distintas trazas. El contexto se conserva en las outboxes para continuar una operación diferida. No existe una única traza abierta durante toda la vida de la donación. Algunos spans incorporan `business.id`, otros nombres de IDs y `business.result.id` cuando el resultado permite extraerlo; no todos los DTOs/listas exponen un ID automáticamente.

## Logs y correlación

En **Explore → Loki**:

```logql
{service_name="donantes-service"} |= "DonacionController.create"
```

Por traza conocida:

```logql
{service_namespace="donatrack"} | trace_id="REEMPLAZAR_POR_TRACE_ID"
```

Los logs Java contienen `trace_id` y `span_id` cuando hay contexto. El campo derivado **Ver traza** abre Tempo. Desde una traza, la configuración permite buscar los logs relacionados. Los IDs individuales se conservan como atributos/campos y no se usan como etiquetas de métricas.

## Importación y planificación

La importación conserva `import_id` y contexto entre pedidos de sus lotes. El dashboard muestra filas, duración por etapa, lotes y trabajo completo. Los tiempos permiten distinguir demora de validación, escritura de perfiles y creación de cuentas/hashes.

La planificación persiste su contexto con `requestId`. La consulta de estado/callback recupera el contexto y enlaza la solicitud entrante cuando corresponde. Se mide por separado la llamada externa, el procesamiento y la duración total hasta procesar el resultado.

Las trazas muestran nuestro acceso al proveedor, no su implementación interna si el proveedor no emite spans hacia este sistema.

## Vocabulario de métricas

| Término | Interpretación |
|---|---|
| `p50` | Mediana de los tiempos. |
| `p95`, `p99` | El 95 % o 99 % de las observaciones termina en ese tiempo o menos. No es un promedio. |
| `rate(…[5m])` | Tasa por segundo calculada en una ventana de cinco minutos. |
| `count`, `sum`, `bucket` | Cantidad, suma y distribución de observaciones de un histograma. |
| `jvm`, `gc` | Máquina virtual Java y recolección de memoria. |
| `outbox pending` | Trabajo guardado que todavía no se confirmó como publicado. |
| Edad del pendiente más viejo | Tiempo acumulado del trabajo que más espera. |
| RabbitMQ “unacked” | Mensajes entregados a consumidores y aún no confirmados. |
| `erlang_vm_process_count` | Procesos livianos internos de Erlang en RabbitMQ; no son contenedores ni procesos del sistema operativo. |

Una cola o outbox creciente junto con edad creciente indica retraso. Un número alto aislado no demuestra un fallo: depende de la carga y de su tendencia.

## PromQL de ejemplo

Tiempo p95 de login:

```promql
histogram_quantile(0.95, sum by (le, outcome) (
  rate(donatrack_operation_duration_seconds_bucket{
    operation="AuthServiceAuthenticationProvider.authenticate"}[5m])
))
```

Pendientes y salud Docker, si está habilitada:

```promql
donatrack_outbox_pending
donatrack_outbox_oldest_age_seconds
donatrack_container_health{health="unhealthy"}
```

## Alertas, retención y límites

Las reglas versionadas se evalúan en Prometheus. Tener una alerta activa visible no significa que se haya enviado un correo: no hay canal externo configurado automáticamente.

Loki, Tempo y Prometheus tienen retención acotada según sus archivos de configuración. Docker rota sus archivos de logs; las colas y el disco son finitos. Una caída antes de exportar, un disco lleno o una indisponibilidad prolongada pueden perder observaciones. Esta infraestructura no asegura auditoría exactamente una vez.

El muestreo se configura con `OTEL_TRACES_SAMPLER_ARG` en Compose. Para una demostración que necesite conservar todas las trazas de prueba puede fijarse a `1.0` y recrear los servicios afectados; no se debe asumir ese valor en el servidor sin comprobarlo. Logs y métricas continúan activos aunque una traza no sea seleccionada. Los logs operativos cubren INFO/WARN/ERROR; los parámetros SQL y cuerpos completos no se capturan deliberadamente. Para cambiar retención, muestreo o destinos, revisar los archivos en [infra/observabilidad](../infra/observabilidad).
