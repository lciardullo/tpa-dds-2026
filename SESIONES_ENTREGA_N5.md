# Pruebas de sesiones — Entrega 5

Guía basada en la implementación de ENTREGA_N5. Los resultados de abajo son los esperados; deben verificarse con el sistema levantado.

## Levantar el sistema

Con Docker Desktop funcionando y `.env` configurado:

```powershell
docker --context desktop-linux compose config --quiet
docker --context desktop-linux compose up -d --build
docker --context desktop-linux compose ps
docker --context desktop-linux compose logs --tail 100 auth-service frontend-service
```

Frontend: http://localhost:8085/login. Auth: http://localhost:8084.
Las bases conservan sus datos en volúmenes. Para detener: `docker --context desktop-linux compose stop`.

Preparar cuentas ADMIN, DONANTE y ENTIDAD (o el rol indicado en ROL_ENTIDAD). Para el donante, usar el alta del panel administrador y Email como contacto: ese flujo crea el perfil y su cuenta. Probar dos donantes con datos diferentes. No hay inicializador de administrador en el código actual; una base Auth vacía requiere preparar la primera cuenta con contraseña BCrypt y sus roles antes de probar el panel.

## Casos prioritarios

| Caso | Cómo probar | Resultado esperado |
|---|---|---|
| Acceso anónimo | Abrir directamente `/admin`, `/donante` y `/beneficiaria` sin iniciar sesión. | Redirección al login; sin datos privados. |
| Login y rol | Entrar con cada cuenta y luego abrir `/login` otra vez. | Panel correspondiente; no vuelve a pedir credenciales mientras la sesión sea válida. |
| Login incorrecto | Usuario inexistente, contraseña equivocada y campos vacíos. | No autentica y muestra un error controlado. |
| Autorización real | Como DONANTE, escribir `/admin` y `/beneficiaria` en la barra del navegador. Repetir con ENTIDAD. | Acceso denegado; ocultar el menú no debe ser la única protección. |
| Aislamiento de usuarios | Entrar con donante A en ventana normal y donante B en incógnito. Consultar perfiles, donaciones y notificaciones. | Cada uno ve y modifica exclusivamente sus datos autorizados. Verificar también las APIs por ID. |
| Pestañas | Abrir varias pestañas del mismo navegador. Cerrar sesión en una y recargar una ruta privada en otra. | Comparten sesión; el logout deja sin acceso a las demás. Una ventana incógnita mantiene su sesión separada. |
| Inactividad | Sin navegar ni hacer solicitudes durante más de 30 minutos, abrir una ruta privada. | Debe pedir login. La sesión tiene un timeout por inactividad, no una duración absoluta de 30 minutos. |
| Renovación automática | Mantener actividad por más de 15 minutos y realizar una acción que consulte un backend. | El access token se renueva sin pedir login ni perder el contexto del usuario. Probar acciones simultáneas cerca del vencimiento. |
| Logout | Usar el botón, volver atrás y recargar una URL privada. | Sesión invalidada, cookie eliminada y acceso bloqueado. GET `/logout` no debe cerrar sesión. |
| CSRF | En herramientas del navegador, repetir un POST de formulario eliminando `_csrf`. | Rechazo y ninguna modificación. El POST normal con token debe funcionar. |
| Cookie y fijación | Revisar Cookies y Network antes/después del login. | `DONATRACK_FRONT_SID` cambia al autenticar; HttpOnly, SameSite=Lax, Path=/; JWTs ausentes de localStorage y HTML. Secure se activa al probar con HTTPS y COOKIE_SECURE=true. |
| Reinicio del frontend | Reiniciar únicamente frontend-service y recargar una ruta privada. | Pide login: las sesiones actuales están en memoria. Las cuentas y los datos siguen en sus bases. |

Para acelerar solamente la prueba de inactividad, definir `FRONTEND_SESSION_TIMEOUT=1m` en `.env`, recrear frontend-service y esperar algo más de un minuto sin solicitudes. Restaurar `30m` al terminar. Esto no cambia la vigencia del JWT.

## Auth por API

Con Postman, obtener los tokens mediante POST `http://localhost:8084/api/auth` con JSON `username` y `password`.

1. Usar el access token en un endpoint protegido: verificar roles y permisos.
2. POST `/api/auth/refresh` con `refreshToken`: devuelve un par nuevo. Reutilizar el refresh anterior debe rechazarse.
3. POST `/api/auth/logout` con el refresh actual: debe responder 204. Reutilizarlo después debe rechazarse.
4. Probar token vencido, firma alterada y refresh usado como access: no deben autorizar acciones.
5. Provocar cinco logins incorrectos: el siguiente intento debe recibir 429; la ventana de bloqueo es de 15 minutos. El límite actual es por IP y, desde el frontend, varios usuarios pueden compartir la IP del contenedor.

El access token dura 15 minutos; el refresh dura 7 días y rota al renovarse. Logout revoca el refresh; un access token emitido puede seguir siendo válido hasta vencer. No esperar revocación inmediata de ese access token por API.

Para probar una renovación fallida, revocar el refresh o detener Auth en un entorno de prueba, esperar el vencimiento del access token y consultar una pantalla que llame a un backend: debe cerrar la sesión y volver al login cuando ya no pueda sostenerla. Una caída momentánea antes del vencimiento no debería expulsar automáticamente al usuario.

## Limitaciones detectadas para revisar antes de entregar

- `/registro` público valida la contraseña y crea el perfil, pero no crea una cuenta en Auth ni guarda esa contraseña. No sirve todavía como prueba de registro y login completos. El alta desde el administrador sí integra ambos servicios.
- El rol de beneficiaria es configurable y por defecto ENTIDAD; confirmar el nombre con los datos de Auth.
- Revisar que los permisos emitidos por Auth coincidan con lo que exigen las APIs, además de los roles del frontend.
- Registrar evidencia de cada prueba: cuenta/rol, pasos, resultado esperado, resultado observado y captura sin contraseñas ni tokens.
