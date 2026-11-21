# java-base-project

## Observabilidad con OpenTelemetry

Los seis servicios Java usan el agente de OpenTelemetry: HTTP entrante y saliente,
JDBC, RabbitMQ, métricas de JVM/HTTP y logs de Logback. El flujo es:

```text
Servicios Java --OTLP--> OpenTelemetry Collector
                          |-- logs ------> Loki
                          |-- trazas ----> Tempo
                          |-- métricas --> endpoint :8889 <-- Prometheus
Grafana consulta Loki, Tempo y Prometheus.
```

La versión del agente se administra en el POM raíz. Cada servicio habilita el
plugin Maven que lo descarga a `target/otel` durante `prepare-package`; su
Dockerfile lo copia y lo activa con `-javaagent`. No agregar simultáneamente un
starter OpenTelemetry o un bridge de tracing: duplicaría la instrumentación.
La configuración común está en `infra/observabilidad/otel-javaagent.properties`;
las variables `OTEL_*` de Compose tienen precedencia. Cada servicio declara un
`OTEL_SERVICE_NAME` distinto, incluso donantes y notificaciones.

Para levantar solamente las herramientas, sin reconstruir las aplicaciones:

```powershell
docker compose up -d loki tempo otel-collector prometheus grafana
```

Para incorporar el agente en las aplicaciones, reconstruirlas con
`docker compose up -d --build`. Si ya estaban ejecutándose, las imágenes anteriores
no tienen el agente. El arranque completo también requiere las variables del
`.env` utilizadas por las otras integraciones del proyecto.

- Grafana: <http://localhost:3000>, usuario/contraseña iniciales `admin`/`admin`.
  Se pueden definir `GRAFANA_ADMIN_USER` y `GRAFANA_ADMIN_PASSWORD` en `.env`
  **antes del primer arranque**; el volumen conserva luego las credenciales.
- Prometheus: <http://localhost:9090>. En Targets debe aparecer `otel-collector`
  en estado UP. Esto valida el scrape; para ver métricas de aplicaciones deben
  estar ejecutándose los servicios instrumentados.
- OTLP local: `localhost:4317` (gRPC) y `localhost:4318` (HTTP/protobuf).
  Grafana, Prometheus y OTLP se publican solo en loopback. Loki y Tempo se
  consultan desde Grafana dentro de Docker.

Las tres fuentes se aprovisionan automáticamente. En **Explore** de Grafana:

- Loki: `{service_name="frontend-service"}`. Los logs con contexto incluyen
  `trace_id` y permiten abrir la traza en Tempo.
- Tempo: `{ resource.service.name = "frontend-service" }`. Visitar el portal
  genera trazas; al abrir un span se puede consultar su contexto en Loki.
- Prometheus: `jvm_memory_used_bytes{service_name="frontend-service"}` o
  `http_server_request_duration_seconds_count`. Las métricas se exportan cada
  15 segundos y Prometheus las consulta cada 15 segundos; esperar unos 30 segundos.

El muestreo predeterminado conserva el 100% de las trazas locales. Para reducirlo,
definir por ejemplo `OTEL_TRACES_SAMPLER_ARG=0.1` en `.env` y recrear los servicios.
`DEPLOYMENT_ENVIRONMENT` vale `local` por defecto. `OTEL_SDK_DISABLED=true`
desactiva la exportación de las aplicaciones al recrearlas.

Para ejecutar un servicio desde el IDE, primero empaquetarlo y agregar a las
opciones de la JVM (rutas relativas a la raíz del repositorio):

```text
-javaagent:frontend-service/target/otel/opentelemetry-javaagent.jar
-Dotel.javaagent.configuration-file=infra/observabilidad/otel-javaagent.properties
-Dotel.service.name=frontend-service
```

Reemplazar el nombre del servicio según corresponda. Fuera de Docker el endpoint
predeterminado es `http://localhost:4318`; `application.yaml` no configura el
agente porque este arranca antes que Spring.

Loki, Tempo y Prometheus conservan aproximadamente siete días de datos en
volúmenes; Grafana también persiste su estado. `docker compose down` conserva
estos volúmenes; `down -v` y `scripts/reiniciar-datos.ps1` los eliminan.
Esta configuración usa almacenamiento local y está pensada para desarrollo.
El Collector usa colas en memoria: una caída prolongada o un reinicio puede
perder telemetría pendiente. Los logs de infraestructura (MySQL, n8n, Nginx,
RabbitMQ, etc.) y las escrituras directas a stdout no se recolectan en esta etapa.

Diagnóstico: `docker compose logs --tail=100 otel-collector loki tempo prometheus grafana`.
Las configuraciones siguen la documentación de
[OpenTelemetry Java Agent](https://opentelemetry.io/docs/zero-code/java/agent/configuration/)
y la [ingesta OTLP de Loki](https://grafana.com/docs/loki/latest/send-data/otel/).

## n8n y Discord con Docker

`docker compose up -d --build --wait --wait-timeout 1200` levanta también n8n.
Incentivos usa `http://n8n:5678/webhook/publicar-insignia`, el endpoint de
producción dentro de la red Docker. No requiere abrir el editor ni pulsar
"Listen for test event". El workflow se importa y publica antes de iniciar n8n;
incentivos espera a que esté saludable.

Agregar `DISCORD_WEBHOOK_URL` al `.env` de la raíz con la URL del webhook del
canal de Discord (ver `n8n/.env.example`). Si falta o tiene formato inválido,
n8n falla al arrancar con un mensaje de configuración. No guardar esa URL en Git.
El valor se incorpora al workflow solamente dentro del contenedor. Si la URL
anterior estuvo compartida o publicada, regenerarla en Discord y actualizar el
`.env`; quitarla del archivo actual no la elimina del historial.

El editor queda en `http://localhost:5678`, accesible solo desde el host.
Crear la cuenta propietaria al abrirlo por primera vez. Los workflows, ejecuciones
y clave de cifrado se conservan en `n8n-data`; respaldar ese volumen de forma
privada. Cada arranque restaura el workflow versionado `n8n/n8nWebhook.json`:
para cambios permanentes, modificar ese archivo. No editar en el editor esperando
que los cambios sobrevivan al siguiente arranque. `docker compose down` conserva
los datos; `down -v` y el script de reinicio de datos también borran n8n.

Para publicar, enviar `POST /publicaciones/insignia` a incentivos (puerto 8081),
con autenticación ADMIN o token interno SERVICE y JSON
`{"usuario":"Ana","insignia":"Solidario"}`. El endpoint confirma éxito después
de que Discord acepta el mensaje (`wait=true`); devuelve 502 si n8n/Discord
fallan y 400 si faltan datos. Los textos se serializan como JSON, se limitan a
2000 caracteres y no generan menciones automáticas. No hay reintentos automáticos:
si se pierde la respuesta tras aceptar Discord el mensaje, un reintento manual
puede duplicarlo. La publicación es explícita mediante este endpoint; completar
una misión no invoca automáticamente esta integración.

### Despliegue en la nube

Copiar el proyecto y configurar el `.env` privado **en el servidor**, con Docker
Engine/Compose y almacenamiento persistente. Ejecutar allí el mismo comando de
arranque y habilitar el inicio automático de Docker. Los servicios tienen
`restart: unless-stopped`. El servidor necesita salida HTTPS hacia Discord;
Discord no necesita conectarse a la PC ni al puerto 5678. Con el conjunto
ejecutándose en el servidor, apagar la PC no interrumpe las publicaciones.

Para administrar n8n remoto, usar un túnel SSH al puerto 5678 o un proxy HTTPS
con acceso restringido. Para HTTPS, configurar `N8N_SECURE_COOKIE=true` y las
opciones de proxy/URL de n8n. No exponer bases, RabbitMQ ni APIs internas a
Internet: el Compose actual publica sus puertos para desarrollo; restringirlos
en el host/firewall al desplegar. Configurar también la URL pública de tracking
(`LOGISTICA_TRACKING_BASE_URL`) y las opciones HTTPS/cookies del portal.

Para una prueba real en PowerShell: `./scripts/probar-discord.ps1`. Envía un único
mensaje al canal configurado usando el token interno del `.env`. Usar solamente
cuando se quiera publicar ese mensaje de prueba.

Diagnóstico: `docker compose ps`, `docker compose logs --tail=100 n8n incentivos-service`
y la vista de ejecuciones de n8n. Un estado saludable comprueba
el proceso; la prueba de entrega requiere invocar la publicación y verificar su
respuesta. La configuración usa los comandos de
[importación y publicación oficiales de n8n](https://docs.n8n.io/hosting/cli-commands/).

## Gestión administrativa

Al iniciar `auth-service`, se crea el usuario `admin` con contraseña `admin` y rol
`ADMIN` únicamente si no existe. Si ya existe, no se modifican su contraseña,
roles ni datos. La cuenta se conserva entre reinicios mediante el volumen de MySQL.

Para probar un arranque desde cero en Windows, ejecutar desde PowerShell:

```powershell
.\scripts\reiniciar-datos.ps1 -WhatIf
.\scripts\reiniciar-datos.ps1 -Levantar
```

El primer comando muestra la operación sin borrar nada. El segundo pide
confirmación, elimina los contenedores y todos los volúmenes de este proyecto y
reconstruye y levanta los servicios. Se pierden las bases de datos (incluido el
admin), imágenes cargadas, mensajes de RabbitMQ y datos/logs de Traccar. Conserva
el código, `.env` y las imágenes Docker. Sin `-Levantar`, solamente realiza el
borrado. También funciona al invocarlo desde otra carpeta.

La primera inicialización de MySQL con volúmenes vacíos puede tardar varios
minutos. Los healthchecks permiten 10 minutos de inicialización y el script
espera hasta 20 minutos por el arranque. Si un intento anterior terminó antes,
ejecutar `docker compose up -d --wait --wait-timeout 1200` para retomarlo.

Después del arranque de Auth, comprobar el acceso en `http://localhost:8085/login`
con usuario `admin` y contraseña `admin`; el script no inserta ese usuario, por lo
que el acceso comprueba la inicialización de la aplicación.

Con una sesión de administrador en el frontend (`http://localhost:8085`):

- **Choferes** (`/admin/choferes`): alta, edición, baja y eliminación. La baja no
  permite interrumpir una ruta en curso y la eliminación conserva los choferes con
  rutas registradas. En una ruta pendiente se puede seleccionar un chofer activo
  sin recrear sus entregas; el backend verifica su disponibilidad.
- **Rutas y entregas** (`/admin/rutas`): desplegar las entregas de cada ruta para
  registrar una entrega realizada, fallida o no recibida.
  Las dos últimas requieren motivo; la fallida requiere indicar si es
  replanificable. Una entrega no recibida o replanificable puede volver a pendiente
  confirmando que regresó al depósito. Se conservan visibles las rutas finalizadas
  con esos casos pendientes de revisión. Los cambios usan los flujos existentes
  de logística y su procesamiento de estados y notificaciones.
  Las fotos de recepción las carga exclusivamente la entidad beneficiaria, al
  confirmar o desde sus donaciones recibidas. Administración puede consultarlas
  y gestionar por separado la foto del bien donado.
- **Categorías, subcategorías y rubros** (`/admin/catalogos`): crear categorías
  de bienes con sus requisitos de conservación/vencimiento, agregar subcategorías
  a una categoría y registrar rubros de personas jurídicas donantes. Los catálogos
  quedan disponibles en los formularios que los consumen.

Las escrituras requieren sesión de administrador y token CSRF. Los permisos del
backend también se comprueban; las credenciales internas no llegan al navegador.

## Importación masiva por CSV

El frontend procesa hasta 500 filas por lote. Hace una validación de cuentas, un
guardado de perfiles y un guardado de cuentas por lote, en lugar de esas llamadas
por cada fila. Donantes precarga los emails, documentos y perfiles existentes antes
de escribir y confirma el lote junto con sus eventos de incentivos. Si una fila
es inválida, revierte ese intento y aísla los rechazos por fila.

Auth calcula los hashes fuera de la transacción con hasta 8 trabajadores por
defecto (`importacion.hash-workers`, máximo 16), manteniendo BCrypt con costo 10.
Las cuentas existentes conservan sus contraseñas y sus roles. Los reintentos
conservan el identificador y la contraseña generada de cada fila; la pantalla
solo confirma los contadores cuando recibió la respuesta completa.

Los logs de frontend incluyen `validacionMs`, `perfilesMs`, `cuentasMs` y
`totalMs` por lote, sin emails ni contraseñas. El trabajo y la descarga de
credenciales siguen perteneciendo a la sesión administradora: mantener esa sesión
y descargar las credenciales antes de reiniciar el frontend.

`scripts/benchmark-importacion.py` mide el flujo HTTP completo, verifica la
descarga de credenciales y prueba iniciar sesión con una cuenta nueva. Debe
ejecutarse contra frontend/Auth y bases **de prueba**, nunca contra datos de uso.
La prueba incluye perfiles, cuentas, hashes y eventos guardados en outbox; no
espera el procesamiento posterior de todos los eventos por los consumidores.
El script falla si hay filas rechazadas o si el total supera 240 segundos.

La medición local de 10.000 perfiles humanos y 10.000 cuentas nuevas tardó
**162,723 segundos (2 min 43 s)**, con cero rechazos, hashes BCrypt costo 10 y
eventos durables verificados en MySQL. El informe está en
`benchmarks/importacion-10000.json`. Se usaron bases de prueba separadas, 16 CPUs
disponibles para Docker y 8 trabajadores de hashes; el resto de los servicios de
negocio estaba detenido. El tiempo cuenta desde la carga del CSV hasta confirmar
la última fila y excluye el arranque de los contenedores. Es una medición en ese
entorno, no una garantía para cualquier hardware o carga concurrente.

## Una cuenta con perfiles de donante y entidad

Auth conserva un único usuario por email. Administración puede registrar un
donante y una entidad con ese mismo email: al crear el segundo perfil debe ingresar
la contraseña actual de la cuenta en ambos campos. Se valida antes de guardar el
perfil, se agrega el rol correspondiente y se conservan el usuario y su contraseña.
No se admiten dos donantes ni dos entidades para el mismo email. Las cuentas de
administración o de servicio no se vinculan mediante estas altas.

Al iniciar sesión se activa un solo rol. En el avatar del perfil, **Operar como**
permite cambiar entre los roles que Auth ya otorgó. El cambio actualiza las vistas,
el perfil asociado, los datos y los permisos de las acciones; no permite obtener
roles nuevos. La selección se aplica a la sesión y sus pestañas. Si se agregó un
perfil durante una sesión abierta, volver a iniciar sesión para recibir los roles
actualizados. Las importaciones CSV conservan su flujo exclusivo de donantes.

## Seguimiento GPS con Traccar en Docker

Los avisos de una donación en traslado enlazan al mapa del portal en
`http://localhost:8085/rutas/{id}/seguimiento`. El enlace pide iniciar sesión y
abre el mapa correspondiente al rol activo, con las entregas autorizadas para
esa cuenta. Para abrirlo desde otra computadora o un celular, configurar
`LOGISTICA_TRACKING_BASE_URL` con la dirección accesible del frontend seguida de
`/rutas` (por ejemplo, `https://donatrack.example/rutas`). Reiniciar Logística
después de cambiar esa variable; los mails ya enviados conservan su enlace original.

Traccar forma parte del `docker-compose.yml`, con una base MySQL independiente y
volúmenes persistentes. Para iniciar solamente el servidor GPS y su base:

```powershell
docker compose up -d traccar
docker compose ps traccar mysql-traccar
```

El primer arranque puede tardar varios minutos mientras MySQL se inicializa y
Traccar crea sus tablas. Esperar a que ambos servicios aparezcan como `healthy`.

También se inicia con `docker compose up -d` junto al resto del sistema. El Compose
requiere las variables existentes `JWT_SECRET` y `API_TOKEN` en `.env`, incluso
cuando se inicia solamente Traccar.

- Panel y API desde la PC: http://localhost:8086.
- API desde los contenedores de la red `donnatrack`: http://traccar:8082/api.
- Recepción de ubicaciones de Traccar Client: puerto TCP `5055`.

El puerto web externo es `8086` porque `logistica-service` ya usa `8082`.
En el primer acceso, registrar la cuenta inicial de administración en el panel de
Traccar. Sus usuarios son independientes de los usuarios de DonnaTrack.

### Primera prueba con un celular

1. Instalar **Traccar Client** (Android o iOS).
2. Conectar el celular a la misma red que la PC. Obtener la IPv4 de la PC con `ipconfig`.
3. Configurar la URL del servidor en la app como `http://IP_DE_LA_PC:5055`.
   `localhost` en el celular apunta al propio teléfono.
4. En el panel de Traccar, agregar un dispositivo con el identificador que muestra
   Traccar Client y un nombre que permita reconocer el camión.
5. Habilitar el servicio y los permisos de ubicación en el celular; comprobar la
   posición y la hora del último reporte en el mapa de Traccar.

Si el firewall bloquea el acceso, permitir TCP `5055` para la red privada. Para
usar el panel desde otro equipo también se necesita acceso al puerto `8086`.
Fuera de la red local, el teléfono necesita un servidor alcanzable por Internet
o una VPN; publicar puertos de Docker no configura el router ni HTTPS.

### Configuración y persistencia

Variables opcionales en `.env`:

```dotenv
TRACCAR_WEB_PORT=8086
TRACCAR_CLIENT_PORT=5055
TRACCAR_DB_PASSWORD=traccar-local
```

La contraseña predeterminada es para desarrollo local. Configurar una propia antes
del primer arranque si se va a exponer el entorno. MySQL inicializa el usuario con
esa contraseña al crear el volumen: modificarla luego en `.env` no cambia el usuario
ya creado en la base.

Las posiciones, dispositivos y usuarios se guardan en `mysql-traccar-data`; los
logs, en `traccar-logs`. `docker compose down` conserva los volúmenes;
`docker compose down -v` los elimina junto con los datos de los demás servicios.
Para diagnosticar el arranque:

```powershell
docker compose logs --tail=100 traccar mysql-traccar
```

### Seguimiento dentro de DonaTrack

1. En Traccar, registrar el dispositivo usando el identificador que muestra
   Traccar Client. No usar el ID numérico interno de Traccar.
2. En DonaTrack, entrar como administrador a **Flota de camiones**, copiar ese mismo
   identificador en **Dispositivo GPS** y guardar. Un dispositivo solo puede
   asociarse a un camión; dejarlo vacío para desvincularlo.
3. Iniciar una ruta con las entregas asignadas al camión y activar Traccar Client.
4. El donante abre `/donante/mapa` y la entidad `/beneficiaria/mapa`. Cada uno ve
   únicamente sus entregas `EN_RUTA` de rutas `EN_CURSO`. Al completar la entrega,
   deja de mostrarse en su seguimiento.

Traccar reenvía cada posición mediante HTTP JSON al endpoint interno
`POST /api/v1/logistica/monitoreo/traccar`, autenticado con `X-API-Token`.
El Compose configura el reenvío y utiliza `API_TOKEN` de `.env`; no hacen falta
credenciales de Traccar en el navegador ni cuentas GPS para donantes o entidades.
El backend usa `device.uniqueId` para resolver el camión, convierte la velocidad
de nudos a km/h y guarda la hora del GPS. Ignora posiciones inválidas, duplicadas,
anteriores a la última conocida y las de dispositivos sin vincular o camiones
inactivos. Los dispositivos sin vincular permanecen disponibles en Traccar y solo
sus nuevos reportes se incorporan después de vincularlos.

El mapa consulta el backend cada 5 segundos mientras la pestaña está visible,
actualiza los marcadores y muestra la antigüedad del reporte. La frecuencia GPS
depende de la configuración y conexión del celular. Ante errores de consulta
conserva los últimos datos e informa que está reintentando; al vencer la sesión
limpia el seguimiento.

Traccar reintenta los reenvíos fallidos hasta 10 veces con una cola limitada a
1000 posiciones. Esa cola no es durable ante reinicios y no se realiza una
importación histórica automática; las posiciones siguen guardadas en la base de
Traccar. La protección contra duplicados y reportes desordenados de la recepción
asume una instancia de `logistica-service`, como define este Compose.

Para aplicar cambios de código y de reenvío:

```powershell
docker compose up -d --build logistica-service frontend-service traccar
```

Referencias: [Docker oficial](https://www.traccar.org/docker/),
[Traccar Client](https://www.traccar.org/client-configuration/) y
[reenvío de posiciones](https://www.traccar.org/forward/).

Esta es una plantilla de proyecto diseñada para:

* Java 21. :warning: Si bien el proyecto no lo limita explícitamente, el comando `mvn verify` no funcionará con versiones más antiguas de Java.
* JUnit 5. :warning: La versión 5 de JUnit es la más nueva del framework y presenta algunas diferencias respecto a la versión "clásica" (JUnit 4). Para mayores detalles, ver:
  * [Apunte de herramientas](https://docs.google.com/document/d/1VYBey56M0UU6C0689hAClAvF9ILE6E7nKIuOqrRJnWQ/edit#heading=h.dnwhvummp994)
  * [Entrada de Blog (en inglés)](https://www.baeldung.com/junit-5-migration)
  * [Entrada de Blog (en español)](https://www.paradigmadigital.com/dev/nos-espera-junit-5/)
* Maven 3.9 o superior (recomendado)

## Ejecutar tests

```
mvn test
```

## Validar el proyecto de forma exhaustiva

```
mvn clean verify
```

Este comando hará lo siguiente:

1. Ejecutará los tests
2. Validará las convenciones de formato mediante checkstyle
3. Detectará la presencia de (ciertos) code smells
4. Validará la cobertura del proyecto

## Entrega del proyecto

Para entregar el proyecto, crear un tag llamado `entrega-final`. Es importante que antes de realizarlo se corra la validación
explicada en el punto anterior. Se recomienda hacerlo de la siguiente forma:

```
mvn clean verify && git tag entrega-final && git push origin HEAD --tags
```

## Configuración del IDE (IntelliJ)

### Usar el SDK de Java 21

1. En **File/Project Structure...**, ir a **Project Settings | Project**
2. En **Project SDK** seleccionar la versión 21 y en **Project language level** seleccionar el nivel 21 (coincidente con el SDK)

![image](https://user-images.githubusercontent.com/39303639/228126065-221b9851-fb96-4f7f-a8e1-010732dc7ef6.png)

### Usar fin de línea unix

1. En **File/Settings...**, ir a **Editor | Code Style**.
2. En la lista **Line separator**, seleccionar `Unix and OS X (\n)`.

![image](https://user-images.githubusercontent.com/39303639/228126546-352289fa-8feb-4b39-99db-d8b860915fea.png)

### Tabular con dos espacios

1. En **File/Settings...**, ir a **Editor | Code Style | Java | Tabs and Indents**.
2. Cambiar **Tab size**, **Indent** y **Continuation indent** a 2, 2 y 4 respectivamente:

![image](https://user-images.githubusercontent.com/39303639/228127009-8c84ea72-969b-4e05-b311-45e3688a4164.png)

### Ordenar los imports

1. En **File/Settings...**, ir a **Editor | Code Style | Java | Imports**.
2. Cambiar **Class count to use import with '\*'** y **Names count to use static import with '\*'** a un número muy alto (ej: 99).
3. En **Import Layout**, dejarlo como se muestra a continuación:
   - `import static all other imports`
   - `<blank line>`
   - `import all other imports`

![image](https://user-images.githubusercontent.com/39303639/228126787-36f9ecff-27f2-4b99-bf11-a6bd89f67087.png)

### Instalar y configurar Checkstyle

1. Instalar el plugin https://plugins.jetbrains.com/plugin/1065-checkstyle-idea
2. En **File/Settings...**, ir a **Tools | Checkstyle**.
3. Configurarlo activando los Checks de Google y una versión de Checkstyle compatible con el plugin (alinear con la usada por `maven-checkstyle-plugin` del proyecto).

![image](https://github.com/dds-utn/java-base-project/assets/11719816/b1edc122-4675-4f8d-bffc-9e3d3366fac6)
