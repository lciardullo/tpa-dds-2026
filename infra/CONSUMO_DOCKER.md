# Consumo de Docker en desarrollo local

La configuracion conserva todos los servicios, bases de datos, redes, volumenes
y mecanismos de entrega. Los valores estan orientados a una carga local moderada;
hay que medir antes de usarlos con mas concurrencia. No representan un ahorro medido.

## Memoria y conexiones

| Componente | Ajuste | Limite total del contenedor |
| --- | --- | --- |
| Seis servicios Spring | Heap inicial de 64 MiB, maximo de 384 MiB; 2 hilos Tomcat iniciales y hasta 50 | 1 GiB por servicio |
| Cuatro servicios JDBC | Hikari: 1 conexion ociosa, hasta 5 conexiones; libera excedentes tras 60 s | Incluido arriba |
| Cinco MySQL | Buffer pool de 64 MiB, hasta 40 conexiones, caches de tablas de 400 entradas y memoria de tablas temporales de 32 MiB | 768 MiB por instancia |
| MongoDB | Cache WiredTiger de 256 MiB; cliente de logistica con hasta 10 conexiones y cierre de ociosas tras 60 s | 768 MiB |
| Traccar | Heap inicial de 64 MiB, maximo de 384 MiB; hasta 5 conexiones JDBC | 1 GiB |
| n8n | Heap old-space de 384 MiB; task runner de 256 MiB | 1 GiB |
| RabbitMQ | 2 schedulers; contrapresion al superar 256 MiB; estadisticas cada 30 s | 768 MiB |
| OpenTelemetry Collector | Objetivo Go de 384 MiB; conserva memory_limiter y colas persistentes | 512 MiB |
| Loki | Objetivo Go de 384 MiB | 512 MiB |
| Tempo | Objetivo Go de 576 MiB | 768 MiB |
| Prometheus | Objetivo Go de 384 MiB | 512 MiB |
| Grafana | Objetivo Go de 288 MiB | 384 MiB |
| Nginx de imagenes / inicializador de almacenamiento | Rotacion de logs | 64 MiB cada uno |
| Documentacion web | MkDocs solo durante el build; Nginx sirve archivos estaticos | 64 MiB |
| Alloy / docker-state, opcionales | Objetivo Go de 288 MiB en Alloy; rotacion de logs | 384 / 128 MiB |
| node-exporter, opcional | Rotacion de logs | 64 MiB |

Los limites de Docker son techos, no reservas ni objetivos de consumo. El heap
Java/Node, la cache MongoDB y el objetivo Go no incluyen toda la memoria del
proceso. Se deja margen para memoria nativa, agentes y procesos auxiliares.
No se limita CPU para evitar alargar innecesariamente el arranque.

MySQL mantiene `performance_schema` para observabilidad y no modifica las
garantias de escritura. RabbitMQ aplica contrapresion a los productores cuando
supera su umbral; no es un mecanismo para descartar mensajes.

Los healthchecks pasan de 10 a 30 s durante la ejecucion normal; durante el
periodo inicial mantienen comprobaciones cada 10 s. El frontend activa la cache
de plantillas Thymeleaf dentro de Docker.

## Observabilidad y disco

- Muestreo de trazas: 25 % de las trazas raiz, respetando la decision del padre
  para mantener coherencia entre servicios. Logs y metricas siguen activos.
- Exportacion y recoleccion de metricas: 30 s; dashboards y datasource alineados
  a ese intervalo. Las reglas de alerta conservan sus expresiones y duraciones.
- Prometheus, Loki y Tempo: retencion de tres dias. Al aplicar el cambio, sus
  mecanismos de retencion pueden eliminar historial anterior a ese plazo.
- n8n conserva el historial de ejecuciones durante 72 horas; no cambia workflows.
- Logs de Docker: tres archivos de hasta 10 MiB por contenedor, en lugar de cinco
  de 50 MiB. Los logs de Traccar guardados en su volumen tienen su propia rotacion.

Hay menos detalle temporal y algunas solicitudes no tendran trazas guardadas.
Los limites y la retencion no reducen automaticamente el tamano del disco virtual
de Docker Desktop ni eliminan imagenes o cache de builds.

## Ajustar y aplicar

Compose permite sobrescribir los valores con variables de entorno o `.env`. Por
ejemplo, para una prueba con mas carga:

```dotenv
JAVA_TOOL_OPTIONS=-Xms64m -Xmx512m -XX:MinHeapFreeRatio=20 -XX:MaxHeapFreeRatio=40
JAVA_MEMORY_LIMIT=1280m
JDBC_MAXIMUM_POOL_SIZE=10
MYSQL_MAX_CONNECTIONS=60
MYSQL_BUFFER_POOL_SIZE=128M
MYSQL_MEMORY_LIMIT=1g
OTEL_TRACES_SAMPLER_ARG=1.0
PROMETHEUS_RETENTION_TIME=7d
```

Los valores por defecto estan en `docker-compose.yml`. Los limites de los extras
estan en sus respectivos archivos Compose. La retencion de Loki y Tempo esta en
`infra/observabilidad/loki.yaml` y `tempo.yaml`; el umbral de RabbitMQ esta en
`infra/rabbitmq/rabbitmq.conf`. Al subir el heap o la cache, revisar tambien el
limite del contenedor. No es necesario reconstruir imagenes para estos ajustes.

```powershell
docker compose config --quiet
docker compose up -d
docker compose stats --no-stream
```

Si se utilizan extras, pasar los mismos archivos `-f` tanto al validar como al
ejecutar. No usar `down -v`: los volumenes contienen los datos de la aplicacion.

Comparar memoria, CPU, tiempos de respuesta y errores con una carga equivalente,
una vez estabilizado el arranque. Revisar `OOMKilled`, reinicios y alarmas de
RabbitMQ antes de bajar mas los limites.

Referencias: [opciones Java 21](https://docs.oracle.com/en/java/javase/21/docs/specs/man/java.html),
[HikariCP](https://github.com/brettwooldridge/HikariCP),
[cache WiredTiger](https://www.mongodb.com/docs/manual/core/wiredtiger/),
[muestreo OpenTelemetry](https://opentelemetry.io/docs/specs/otel/configuration/sdk-environment-variables/),
[memoria RabbitMQ](https://www.rabbitmq.com/docs/memory),
[limites Docker](https://docs.docker.com/engine/containers/resource_constraints/).
