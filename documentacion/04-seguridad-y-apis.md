# Seguridad y APIs

[Índice](README.md) · [Flujos](02-flujos.md)

## Dos límites de autenticación

El portal es stateful: tiene login, sesión y CSRF. Las APIs de negocio usan autenticación por solicitud y configuración stateless. La cookie del portal no autentica directamente una llamada hecha con curl a un backend.

| Credencial | Uso |
|---|---|
| `DONATRACK_FRONT_SID` | Cookie de la sesión del portal; HttpOnly, SameSite=Lax y Secure configurable. |
| `Authorization: Bearer …` | Access token firmado por Auth; el backend valida emisor, firma, expiración y tipo. |
| Refresh token | Auth lo administra y rota al renovar; el portal conserva el nuevo valor en su sesión. |
| `X-API-Token` | Integraciones internas autorizadas como `ROLE_SERVICE`; no sustituye los permisos de cada endpoint. |
| Secreto del callback del planificador | Verificación específica de esa integración externa. |

JWT utiliza HS256 y `JWT_SECRET` compartido entre emisor y validadores. El emisor es `auth-service`; roles y permisos viajan como claims. Un refresh token no se admite como access token. Compartir la clave simétrica simplifica el despliegue, pero amplía el conjunto de componentes que deben protegerla.

## Roles y alcance de los datos

ADMIN administra recursos, DONANTE accede a su portal y ENTIDAD a sus necesidades/entregas. El nombre del rol de entidad es configurable mediante `ROL_ENTIDAD`. SERVICE identifica comunicación interna, con acceso solo donde esté expresamente permitido.

El frontend controla rutas y ofrece menús según el rol activo. Los servicios vuelven a comprobar autenticación y autorización. Las consultas de datos propios aplican además restricciones por identidad: conocer el ID de otro usuario no debe bastar para ver su información.

## Respuestas y sesión

| Situación | Comportamiento |
|---|---|
| Anónimo visita una página protegida | Redirección al login. |
| Usuario sin permiso visita `/admin` o `/donantes` por GET/HEAD | 404 con una página del portal y retorno a su panel. |
| Escritura sin permisos | Rechazo por seguridad; no se ejecuta el caso de negocio. |
| Formulario sin CSRF válido | Login si no hay sesión; aviso de formulario vencido si la hay. |
| API sin credenciales válidas | 401 según la configuración de seguridad de la API. |
| API autenticada sin permiso | 403. |

El 404 del portal no cambia a 404 todas las respuestas de las APIs ni todos los errores de rol del sistema.

## Contraseñas, bienvenida y limitación

Las contraseñas se guardan con BCrypt. El inicializador crea `admin`/`admin` solo si esa cuenta no existe; no restablece una contraseña ya cambiada. Las credenciales de bienvenida pendientes se cifran con AES-GCM mediante el módulo compartido.

`LoginRateLimiter` limita fallos por IP con una ventana de 15 minutos y un máximo de 5; usa memoria de la instancia. No es un rate limiter global de todas las rutas, no se comparte entre réplicas y se pierde al reiniciar. Detrás de un proxy hay que revisar la IP que recibe la aplicación para no tratar a todos los clientes como uno solo.

## Contratos HTTP principales

Las rutas siguientes son una guía de entrada; los DTOs, controllers y OpenAPI son la referencia para campos y permisos exactos. Los comandos con efectos de negocio requieren credenciales válidas y datos del entorno.

| Servicio | Contrato | Propósito |
|---|---|---|
| Donantes | `/api/v1/donaciones` | Crear, consultar y modificar donaciones según método/permisos. |
| Donantes | `POST /api/v1/asignaciones/donaciones-segmentadas/{donacionSegmentadaId}/ranking` | Calcular candidatos de asignación. |
| Donantes | `POST /graphql` | Consultar segmentos con filtros y selección de campos. |
| Logística | `POST /api/v1/logistica/planificador/solicitudes` | Disparar planificación. |
| Logística | `POST /api/v1/logistica/planificador/callback` | Recibir el resultado diferido del proveedor. |
| Logística | `POST /api/v1/logistica/monitoreo/traccar` | Recibir una posición reenviada por Traccar. |
| Incentivos | `POST /publicaciones/insignia` | Publicar explícitamente mediante n8n. |
| APIs | `/actuator/health` | Verificar la salud usada por los healthchecks. |

Las APIs que incluyen Springdoc exponen `/v3/api-docs` y Swagger UI. Consultar los controllers de cada servicio; no asumir que todo el frontend tiene un OpenAPI de pantallas.

## Ejemplo GraphQL

Enviar a `http://localhost:8083/graphql`, autenticado con bearer válido o con la credencial interna permitida:

```graphql
query {
  donaciones(pagina: 0, tamanio: 20) {
    id
    descripcion
    cantidad
    estadoActual
    entidadBeneficiaria
  }
}
```

Filtros disponibles: `estado`, `categoria`, `subcategoria`, `desde`, `hasta`, `donanteId`, `pagina` y `tamanio`. La página empieza en cero, el tamaño predeterminado es 50 y el máximo 100. También existe `donacion(id: ID!)`. Un DONANTE solo puede consultar datos autorizados de su identidad; pasar otro `donanteId` no concede acceso.

## Eventos y consistencia

| Ruta de evento | Productor → consumidor | Objetivo |
|---|---|---|
| `incentivos.perfil` | Donantes → Incentivos | Sincronizar la proyección del perfil. |
| `incentivos.donacion` | Donantes → Incentivos | Registrar actividad efectivizada. |
| `donacion.asignada` | Donantes → Notificaciones | Avisar el destino de una donación. |
| `donante.aviso`, `donante.inactivo` | Donantes → Notificaciones | Bienvenida/avisos e inactividad según el evento. |
| `donante.mision-cumplida`, `donante.cambio-categoria` | Incentivos → Notificaciones | Comunicar logros y cambios. |
| `notificacion.logistica` | Logística → Notificaciones | Avisos de la operación logística. |
| Evento de estado logístico | Logística → Donantes | Sincronizar estado por segmento y versión. |

El nombre exacto de colas, bindings y rutas se configura en `RabbitMQConfig`, `EstadosLogisticaRabbitConfig` y los YAML de los servicios. No se debe cambiar un binding suponiendo que la aplicación lo descubrirá automáticamente.

## Archivos y privacidad

Las imágenes válidas se publican con nombres UUID y extensiones admitidas. El almacenamiento y el servicio Nginx separan los archivos de las páginas del portal. Las fotos de recepción se gestionan desde la entidad; su publicación requiere la opción correspondiente.

La telemetría no serializa formularios, respuestas completas, credenciales de CSV ni cuerpos HTTP. Los IDs permitidos pueden estar en los atributos de las trazas/logs. Antes de compartir un log o exportar un dashboard, comprobar su alcance; el objetivo no es publicar datos personales.

## Fuentes

[JwtUtil](../auth-service/src/main/java/ar/edu/utn/frba/service/JwtUtil.java), [LoginRateLimiter](../auth-service/src/main/java/ar/edu/utn/frba/service/LoginRateLimiter.java), [TokenRelayFilter](../frontend-service/src/main/java/ar/edu/utn/frba/frontend/security/TokenRelayFilter.java), [SecurityConfig del portal](../frontend-service/src/main/java/ar/edu/utn/frba/frontend/config/SecurityConfig.java), [GraphQL](../donantes-service/src/main/resources/graphql/donaciones.graphqls).
