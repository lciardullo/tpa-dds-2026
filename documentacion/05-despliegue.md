# Despliegue y operación

[Índice](README.md) · [Observabilidad](06-observabilidad.md)

## Requisitos y configuración

Para ejecutar el conjunto se necesita Docker Engine con Compose y almacenamiento persistente. Para desarrollar o ejecutar Maven fuera de Docker se necesita Java 21; el repositorio incluye Maven Wrapper. Los Dockerfiles construyen desde la raíz para resolver los módulos compartidos y reutilizar caché de dependencias.

El `.env` pertenece al entorno y no se versiona. No copiar secretos a capturas, documentación o comandos que luego se compartan. `n8n/.env.example` describe la variable de Discord, pero **el archivo que consume Compose es el `.env` de la raíz**.

| Variable | Uso / condición |
|---|---|
| `JWT_SECRET` | Firma y validación JWT. Definir un secreto adecuado de al menos 32 caracteres. |
| `API_TOKEN` | Autenticación de integraciones internas. Obligatorio en la configuración Compose. |
| `DISCORD_WEBHOOK_URL` | URL válida del webhook. El arranque actual de n8n falla si falta o tiene formato inválido. |
| `GRAFANA_ADMIN_USER`, `GRAFANA_ADMIN_PASSWORD` | Credenciales iniciales; defaults locales `admin`/`admin`. No restablecen una cuenta ya inicializada. |
| `COOKIE_SECURE`, `REQUIRE_HTTPS` | Ajustes de cookies/HTTPS cuando se publica detrás del proxy correspondiente. |
| `LOGISTICA_TRACKING_BASE_URL` | Opcional. Reemplaza la base para los enlaces de seguimiento y debe incluir `/rutas`. Por defecto se usa `DONATRACK_PUBLIC_URL` seguida de `/rutas`. |
| `DONATRACK_PUBLIC_URL` | URL base del portal, sin barra final. Se usa para los correos de bienvenida y seguimiento. Compose usa `https://donatrackutng23.com` por defecto. En desarrollo se puede configurar `http://localhost:8085`. |
| `LOGISTICA_PUBLIC_BASE_URL` | Base pública de Logística para la integración de callback, según la configuración elegida. |
| `PLANIFICADOR_RUTAS_URL`, `ROUTE_GENERATOR_API_KEY`, `ROUTE_GENERATOR_CLIENT_SECRET` | Acceso al proveedor de planificación. |
| `TRACCAR_WEB_PORT`, `TRACCAR_CLIENT_PORT` | Puertos de Traccar; defaults 8086 y 5055. |
| `TRACCAR_DB_PASSWORD` | Credencial de la base de Traccar al inicializarla. |
| `MONGO_MONITOR_USERNAME`, `MONGO_MONITOR_PASSWORD` | Usuario dedicado de métricas MongoDB. |

Los YAML contienen más variables de bases, servicios y proveedores. Los defaults de desarrollo no equivalen a una configuración productiva. Revisar [Compose](../docker-compose.yml) y los `application.yaml` antes de publicar el entorno. La configuración SMTP/Twilio está implementada en los helpers de Notificaciones y debe revisarse allí; no se presupone una configuración completa por variables de entorno.

## Arranque base

Desde la raíz:

```bash
docker compose config --quiet
docker compose up -d --build --wait --wait-timeout 1200
docker compose ps
```

El primer inicio de MySQL puede tardar varios minutos. `--wait` permite distinguir contenedores iniciados de dependencias saludables. No borrar volúmenes para resolver una espera sin diagnosticarla.

## Recursos y logs de contenedores

El overlay requiere acceso al socket Docker. El comando que debe usarse una vez decidida su habilitación es:

```bash
docker compose -f docker-compose.yml -f docker-compose.docker-observability.yml up -d --build
```

Para sumar métricas del host Linux a ese mismo conjunto:

```bash
docker compose -f docker-compose.yml -f docker-compose.docker-observability.yml -f docker-compose.host-metrics.yml up -d --build
```

Mantener los mismos archivos `-f` al administrar el conjunto evita confundir qué servicios opcionales están activos. El overlay del host requiere lectura de su filesystem y namespace PID. En Docker Desktop describe la VM Linux de Docker, no toda la máquina Windows.

## Accesos y puertos

| Componente | Puerto del host por defecto | Observación |
|---|---|---|
| Portal | 8085 | Punto de entrada de usuarios. |
| Auth | 8084 | API de identidad. |
| Donantes | 8083 | API de donaciones y GraphQL. |
| Logística | 8082 | API logística. |
| Incentivos | 8081 | API de gamificación. |
| Notificaciones | 8080 | API; **no es el frontend**. |
| Grafana | 3000 | Publicado en loopback. |
| Prometheus | 9090 | Publicado en loopback. |
| n8n | 5678 | Editor publicado en loopback. |
| Traccar web | 8086 | Panel de GPS; internamente usa 8082. |
| Traccar Client | 5055 | Recepción del dispositivo; necesita conectividad real desde el celular. |

El Compose publica también puertos de desarrollo de infraestructura y APIs. Revisar los bindings/firewall en nube. El Nginx de `imagenes-service` sirve archivos: **no es un reverse proxy TLS del portal**. El repositorio no acredita por sí solo un dominio, certificado o proxy público ya configurados en el VPS.

## Acceso mediante SSH

Ejecutar en la computadora desde la que se abrirá el navegador:

```bash
ssh -L 8085:127.0.0.1:8085 -L 3000:127.0.0.1:3000 root@IP_DEL_SERVIDOR
```

Mantener abierta esa terminal y abrir `http://localhost:8085` y `http://localhost:3000`. El puerto de la izquierda pertenece a la PC; el de la derecha al servidor. Si el 8085 local está ocupado:

```bash
ssh -L 18085:127.0.0.1:8085 -L 13000:127.0.0.1:3000 root@IP_DEL_SERVIDOR
```

En ese caso abrir `http://localhost:18085` y `http://localhost:13000`. Para el editor n8n se puede agregar `-L 5678:127.0.0.1:5678`.

## Publicación en nube

El portal público necesita un DNS que apunte al servidor, un punto de entrada HTTP/HTTPS y conectividad configurada en el host. La aplicación puede usar el mismo dominio con subdominios; el repositorio no impone comprar otro dominio. La forma concreta de proxy/DNS depende de la infraestructura del servidor.

Para el callback, el planificador necesita alcanzar la URL configurada de Logística. El teléfono necesita alcanzar Traccar en su puerto de recepción. Un túnel de la PC hacia el portal no da automáticamente conectividad al proveedor externo ni al celular.

Los servicios usan `restart: unless-stopped`. Esto reinicia procesos que terminan; no reinicia por sí solo un contenedor que solo queda `unhealthy`. Los healthchecks y alertas ayudan a detectar la situación, pero no constituyen un controlador de recuperación automática por salud.

## Actualización de una aplicación

Si el servidor está en la rama de entrega:

```bash
git status --short
git pull --ff-only
docker compose up -d --build --no-deps frontend-service
```

Ese último comando sirve para cambios exclusivos del frontend cuando sus dependencias ya están saludables. Si cambian módulos compartidos, contratos o Compose, reconstruir los servicios afectados o el conjunto. No reemplazar cambios locales del servidor sin revisarlos.

## Persistencia

Los volúmenes conservan bases SQL, MongoDB, RabbitMQ, imágenes, datos de n8n/Traccar y observabilidad. `docker compose down` conserva los volúmenes por defecto. `docker compose down -v` y `scripts/reiniciar-datos.ps1` pueden eliminar datos y no forman parte del arranque ordinario.

Respaldar por componente y probar restauraciones; copiar solo el repositorio no respalda los datos. En n8n se debe conservar también su información de cifrado. Cambiar una contraseña en `.env` después de crear un volumen MySQL no cambia automáticamente la cuenta ya existente en esa base.

## Diagnóstico por síntoma

| Síntoma | Comprobación |
|---|---|
| Muchos servicios dicen “interrupted by unmet condition” | Buscar primero la dependencia que figura como fallida. |
| n8n reinicia con “Configurar DISCORD_WEBHOOK_URL…” | Corregir el `.env` raíz del servidor y recrear n8n; no compartir el webhook. |
| El 8080 devuelve 401 | Es Notificaciones; el portal usa 8085. |
| Túnel abierto pero aplicación inaccesible | Confirmar puerto remoto 8085 y comprobar la aplicación desde el servidor. |
| Grafana muestra “No data” | Revisar período, actividad y salud del Collector/Prometheus; Docker requiere su overlay. |
| La entrega cambia en Logística pero no en Donantes | Revisar pendientes de outbox, RabbitMQ y consumidor de estados. |
| No llega un correo | Distinguir evento publicado, notificación guardada, envío pendiente y respuesta del proveedor. |
| No vuelve la planificación | Revisar requestId, conectividad de callback, credenciales, consulta de estado y materialización. |

Comandos de lectura útiles, ejecutados en el servidor:

```bash
docker compose ps
docker compose logs --tail=100 n8n
docker compose logs --tail=100 otel-collector donantes-service logistica-service
curl -I http://127.0.0.1:8085/login
curl -I http://127.0.0.1:3000/login
```

Para recrear n8n después de corregir sus variables:

```bash
docker compose up -d --force-recreate n8n
docker compose up -d --build
```

El workflow versionado se importa/publica en cada arranque. Una edición hecha únicamente en el editor puede sobrescribirse en el próximo inicio; guardar los cambios permanentes en los archivos del proyecto.
