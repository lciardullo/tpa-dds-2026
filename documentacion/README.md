# Documentación de DonaTrack

DonaTrack administra donantes, entidades beneficiarias, necesidades, donaciones, rutas de entrega e incentivos. El portal reúne esas funciones y los servicios se coordinan mediante HTTP y eventos RabbitMQ.

Esta guía describe la implementación revisada el **21 de noviembre de 2026**, tomando como referencia funcional el commit `b6f0361`. Las decisiones se justifican a partir del código; no se presentan como funcionalidades terminadas los puntos que siguen pendientes. Los puertos y comandos corresponden al despliegue del repositorio, no a una configuración particular del servidor. Los límites de recursos, intervalos, retención y muestreo deben consultarse en los archivos de configuración vigentes, que pueden ajustarse independientemente de los flujos.

## Recorrido de lectura

| Documento | Contenido |
|---|---|
| [Arquitectura y estructura](01-arquitectura.md) | Módulos, responsabilidades, tecnologías, datos y comunicaciones. |
| [Flujos funcionales](02-flujos.md) | Acceso, importación, donación, asignación, entrega, GPS e incentivos. |
| [Decisiones de diseño](03-decisiones.md) | Motivos, implementación y consecuencias de las decisiones principales. |
| [Seguridad y APIs](04-seguridad-y-apis.md) | Sesión, JWT, autorización, permisos y contratos de integración. |
| [Despliegue y operación](05-despliegue.md) | Arranque, variables, nube, SSH, persistencia y diagnóstico. |
| [Observabilidad](06-observabilidad.md) | Dashboards, métricas, logs, trazas y ejemplos de consultas. |
| [Pruebas y límites](07-pruebas-y-limites.md) | Cómo verificar el sistema, evidencia disponible y faltantes conocidos. |
| [Diagramas](diagramas/README.md) | Arquitectura, secuencias, datos, estados y despliegue. |

## Diagramas interactivos

- [Servicios y eventos](diagramas/servicios.html): responsabilidades y relaciones principales.
- [Confirmación de entrega](diagramas/entrega.html): persistencia y propagación asincrónica del estado.

Los HTML son autónomos: descargarlos o abrirlos en un navegador. Su contenido está en español; los controles fijos del visor Archify y su atributo de idioma utilizan el inglés como fallback. Los archivos JSON contiguos son las fuentes editables. Los mapas completos en Mermaid complementan las vistas simplificadas.

## Inicio rápido

Desde la raíz del repositorio, configurar un `.env` privado con `JWT_SECRET`, `API_TOKEN` y un `DISCORD_WEBHOOK_URL` válido. El webhook es obligatorio para el arranque actual de n8n. Consultar el resto de las variables y condiciones en [Despliegue](05-despliegue.md).

```bash
docker compose up -d --build --wait --wait-timeout 1200
```

| Acceso local | Dirección |
|---|---|
| Portal | http://localhost:8085 |
| Documentación web | http://localhost:8000 |
| Grafana | http://localhost:3000 |
| Prometheus | http://localhost:9090 |
| n8n | http://localhost:5678 |
| Traccar | http://localhost:8086 |

El puerto **8080 pertenece a Notificaciones**. El portal usa **8085**.

La documentación se genera con MkDocs y se sirve como archivos estáticos con
Nginx. Para levantar o actualizar solo esta web, ejecutar
`docker compose up -d --build docs`. Incluye buscador, menú de navegación,
diagramas Mermaid y las vistas HTML interactivas. Las referencias al código se
abren en GitHub; los Markdown originales conservan sus enlaces relativos.

## Convenciones de esta documentación

“Donantes” identifica a `donantes-service`, que también es dueño de las donaciones y necesidades. “Entrega” identifica el agregado logístico, mientras que “donación segmentada” es la unidad del dominio de Donantes que se asigna y cambia de estado. Los identificadores entre servicios son referencias; no hay una base de datos compartida ni una transacción global.

Los documentos anteriores de entregas N5/N6 y las justificaciones históricas se conservan como antecedentes. Para entender la implementación actual, comenzar por esta carpeta y por el código enlazado en cada sección.
