# Prueba de los flujos mínimos de DonaTrack

Fecha: 13/10/2026, America/Buenos_Aires. Código: estado actual del workspace, incluidos los cambios locales que ya estaban presentes. La aplicación quedó levantada en [localhost:8085](http://localhost:8085/login).

Se ejecutó `mvnw.cmd -B verify` con Java 21: **185 tests, 0 fallos, 0 errores y 0 omitidos**. En las comprobaciones integradas hay **64 registros: 51 con resultado esperado y 13 fallidos**. Estos registros incluyen preparación de fixtures y comprobaciones parciales; no equivalen a 64 flujos completos aprobados.

## Resultado por flujo del PDF

| Flujo | Resultado | Evidencia y límites |
|---|---|---|
| 1. CSV y primer acceso | **Falla** | Se seleccionó y procesó en el navegador un CSV sintético con 10.001 filas. La pantalla anuncia 20.412 filas y 18.940 usuarios creados, pero la base Auth contiene **0** usuarios con el prefijo del CSV. El JavaScript solo muestra cifras fijas después de un temporizador; no envía el archivo. No se pudo probar recepción de credenciales ni primer acceso procedentes de la importación. |
| 2. Necesidades de la entidad | **Parcial** | La entidad A creó desde sus formularios una extraordinaria de 30 sillas y una recurrente semanal de 100 paquetes de fideos; ambas se persistieron y aparecen en el listado. La entidad B también ve las necesidades de A. El listado no presenta cobertura. No se ejecutó el cambio de período; en el código no se encontró una tarea que invoque `reiniciarCiclo`. |
| 3. Recepción y segmentación | **Parcial** | Un formulario guardó 6 sillas usadas, 1 mesa nueva, 100 paquetes de fideos y 50 conservas, con fechas futuras en alimentos. Donación original **13**, segmentos **13–16**, todos inicialmente `En Depósito`. Se comprobó la división por subcategoría. No se probó por UI la separación de dos bienes de una misma subcategoría con distinto estado/vencimiento. La foto del bien no se guarda: el servicio del formulario envía `fotoUrl=null`. |
| 4. Matchmaking y destino | **Pasa en el alcance probado** | Los POST del frontend devolvieron los dos rankings; se eligió la entidad A para los segmentos de sillas y fideos. Se confirmó por API la entidad destino y estado `Asignada`, mostrado en la UI como asignación realizada. Llegaron **4 correos**: donante y entidad por cada asignación. |
| 5. Planificación y salida | **Parcial** | La solicitud real al optimizador devolvió `PENDING`; el polling posterior recibió `COMPLETED` y materializó la ruta **4**, incluyendo el lote de prueba. No es instantánea: el polling está configurado cada 5 minutos. La ruta manual creada con el POST público no se pudo iniciar: **400**, falta `idDonacionSegmentada`. Se preparó una ruta independiente para los siguientes casos. El enlace enviado en los avisos de salida devuelve **404**. La ejecución como chofer quedó pendiente de preparar una cuenta autorizada. |
| 6. GPS y recepción | **Parcial** | Se enviaron dos posiciones con la credencial SERVICE existente, simulando el componente del camión; ambas devolvieron **201**. Los mapas del donante y la entidad, al solicitarlos nuevamente, incluyen el camión y la última coordenada. La entidad confirmó su recepción desde el frontend; entrega `ENTREGADA` y segmento `Entregada`, con avisos SMTP posteriores. No se probó movimiento continuo en el navegador: `portal-mapa.js` solo dibuja los datos incluidos al cargar la página y no consulta actualizaciones. La foto de recepción se descarta y la landing usa coordenadas de ejemplo. |
| 7. Cobertura y siguiente período | **Falla** | Tras confirmar la recepción de 6 sillas, la necesidad continúa con **cant_recibida=0, cant_requerida=30**. Tampoco aparecen cantidad restante ni estado satisfecha. El método de registrar cantidad recibida no está conectado al circuito de recepción. No se probó satisfacción total ni renovación temporal, porque la cobertura parcial ya falla y no se encontró el disparo de renovación. |
| 8. Incentivos, difusión y ranking | **Falla integrada** | El alta y las asignaciones llaman a incentivos sin credenciales: el servicio devuelve **401** y el cliente descarta el fallo. Para el donante nuevo, métricas devuelve 200 vacío y misiones **500: donante inexistente**. El ranking mensual se genera y consulta, pero queda vacío. No se pudo completar el ciclo natural de misión/insignia/categoría; no se publicó en redes sociales. |
| Error 1. Accesos | **Pasa en el alcance probado** | Rutas privadas anónimas → login; creación por API sin token o con token vencido → **401**; donante en pantallas administrativas o matchmaking → **403**; POST sin CSRF → **403**. Una entidad ajena no pudo confirmar la entrega de A. Se encontraron errores de aislamiento de necesidades, registrados por separado. |
| Error 2. Datos inválidos | **Parcial** | Cantidad negativa y descripción vacía de necesidad se rechazan con mensajes y sin incrementar los registros. Una donación con alimento vencido el **01/01/2020** sí se guardó: falla el control de vencimiento pasado. |
| Error 3. Entrega fallida | **Parcial** | Por API con ADMIN se registró el motivo; el segmento pasa a `Entrega Fallida` y la entrega a `REPLANIFICABLE`. Llegaron dos avisos con el motivo, al donante y a la entidad. Falta aviso al administrador. No se ejecutó la acción con credencial de chofer ni el ciclo completo de retorno a depósito y nueva planificación. |
| Resiliencia. Caída de notificaciones | **Pasa en el alcance probado** | Se detuvo únicamente notificaciones-service. La entidad confirmó la recepción desde el portal, con HTTP **200** y persistencia de la entrega. Se restauró el servicio y llegaron los **2 correos pendientes**, sin reiniciar el resto. Se verificó la persistencia de la acción durante la caída; posteriormente apareció una regresión de estado por una planificación concurrente, detallada abajo. No se probó la caída de incentivos. |

## Fallas para corregir

1. **Aislamiento de necesidades:** entrar como entidad B y abrir `/beneficiaria/necesidades`; aparecen las necesidades de A. `BeneficiariaPortalService.necesidades()` lista todas y el DTO no incluye la entidad propietaria.
2. **Incentivos sin autenticación:** crear donante y asignar sus donaciones. Los logs de donantes-service muestran `401 Unauthorized` al sincronizar el perfil y procesar las donaciones. `IncentivosClient` no agrega JWT ni la credencial interna y captura el error sin dejar un reintento.
3. **Cobertura sin actualización:** confirmar entrega de las 6 sillas y consultar `necesidad`: la cantidad recibida sigue en cero. El método `registrarCantRecibida` no tiene llamadas desde los servicios de recepción.
4. **Retroceso de una donación entregada:** con una solicitud de planificación pendiente, confirmar entrega en una ruta independiente. Al completar el polling, el materializador marca el segmento como `Lista Para Entregar` aunque ya había sido confirmado `Entregada`. Ocurrió con el segmento **13**. El caso utiliza una ruta de prueba precargada de forma independiente y una planificación en vuelo del mismo segmento; no certifica que la UI permita generar esa concurrencia de forma normal.
5. **Vencimiento pasado:** el formulario admite 01/01/2020 y persiste la donación. La validación exige fecha presente para la categoría, pero no que sea futura.
6. **Ruta manual incompleta:** `POST /api/v1/rutas` construye entregas sin el identificador segmentado. Iniciar la ruta devuelve 400. Para aislar los casos 6 y Error 3 se precargó explícitamente el vínculo de **solo las entregas de prueba** en Mongo; esto no se contó como reparación de la aplicación.
7. **Enlace de seguimiento roto:** el correo contiene `http://localhost:8082/api/v1/rutas/2/seguimiento`; incluso con credencial ADMIN devuelve 404.
8. **CSV y fotografías:** la pantalla CSV simula resultados; las fotos del bien y del comprobante no se envían a persistencia.
9. **Mapa sin actualización continua:** la página usa datos iniciales; no existe polling, SSE o WebSocket en `portal-mapa.js`. Además, una posición recién enviada figura como “hace 3 h”, por la diferencia entre fechas locales del emisor y la zona horaria del contenedor.
10. **Aviso de incidente incompleto:** el publisher notifica donante y entidad, sin administrador.

## Evidencias

- [Resultado de cada comprobación](./resultados.json).
- [Captura del CSV simulado](./csv-simulado.jpg).
- [Correos SMTP capturados](./correos-prueba.json): asignación, salida, recepción y entrega no concretada.
- [Ranking mensual](./ranking-mensual.json).
- HTML y JSON de rankings, necesidades y mapas en esta carpeta. Las respuestas de ranking contienen datos preexistentes de la base; conservarlas como evidencia local.
- Scripts usados: `tmp/flujos_pdf_prueba.py`, `tmp/flujos_pdf_continuar.py`, `tmp/flujos_pdf_cerrar.py`. Son una secuencia con preparación y verificaciones; no una suite de CI. Las cuentas y tokens se conservan únicamente en el archivo temporal local `donatrack-fixtures-flujos.json`.

## Estado del entorno y límites

Todos los servicios quedaron iniciados, las bases y RabbitMQ saludables. Se añadió un buzón local [Mailpit](http://localhost:8025) y se configuró notificaciones-service para enviar allí durante las pruebas. El archivo `.env` no se modificó. El override utilizado está en el directorio TEMP del usuario como `donatrack-flujos-override.yml`; contiene únicamente configuración del buzón de prueba.

Se usaron bases persistentes que ya tenían datos y solicitudes de planificación. El polling materializó tanto una solicitud anterior como la solicitud de esta prueba. No se limpiaron ni reiniciaron volúmenes. Permanecen los fixtures identificados **QAFLUJO220024**: un administrador temporal, un donante, dos entidades, catálogo de prueba, necesidades, donaciones y recursos logísticos. Los correos se capturaron localmente. No se modificó código de la aplicación en esta tarea.

Se confirmó que la cuenta existente `admin` autentica correctamente y tiene rol ADMIN y permiso `INICIAR_RUTA`. Después de la respuesta del usuario, se intentó preparar una cuenta de chofer; la revisión automática volvió a rechazar la creación porque interpretó la autorización como uso de la cuenta existente y no como modificación explícita de roles/permisos persistentes. La cuenta de chofer y sus permisos **no se crearon**. Para cerrar las pruebas específicas de ese actor se necesita una cuenta existente configurada o autorización inequívoca para prepararla. Además, por inspección de código, el frontend solo habilita ADMIN, DONANTE y ENTIDAD: no ofrece actualmente acceso con rol CHOFER.

## Ngrok y callback del proveedor

Ngrok quedó iniciado hacia `http://localhost:8082`, con URL pública `https://discolor-reword-spearman.ngrok-free.dev`. Se actualizó el grupo del proveedor mediante `PATCH /api/v1/groups/me`; respondió **200** y confirmó `callbackUrl=https://discolor-reword-spearman.ngrok-free.dev/api/v1/logistica/planificador/callback`. Esa URL ya coincide con la variable existente de la colección Postman, por lo que no fue necesario modificarla.

Se comprobó el endpoint público HTTPS con validación TLS normal de Windows: **401** para un POST sin firma y **200** para una prueba HMAC firmada con evento `routing.probe`, que no modifica rutas. La prueba valida el túnel y el receptor; no se generó otra planificación real para forzar una llamada del proveedor. [Evidencia de configuración y respuestas](./ngrok-callback.json).

Este informe distingue ejecución integrada, verificación de código y casos pendientes. Los resultados de la suite automatizada no certifican todos los pasos del PDF.

## Corrección aplicada: revalidación de resultados atrasados

Se implementó el primer cambio solicitado: antes de materializar cada ruta se vuelve a consultar qué segmentos siguen asignados y se excluyen las entregas que avanzaron de estado o cuyos segmentos ya están en una ruta pendiente/en curso con una entrega activa. Las entregas replanificables de una ruta anterior no bloquean una nueva planificación válida. Si la ruta queda vacía, se descarta antes de asignar chofer o escribir estados. El registro del callback incluye únicamente las rutas materializadas.

Se ejecutó `mvnw.cmd -B -pl logistica-service -am verify`: **41 tests de logística, sin fallos ni errores**, incluidos casos de resultados obsoletos, rutas mixtas, segmentos ocupados, rutas vacías y servicio de donaciones indisponible. También pasó `git diff --check` para los archivos modificados. Los resultados integrados anteriores se conservan como evidencia del comportamiento previo; no se repitió ese circuito completo después de la corrección.

Este cambio revalida disponibilidad; todavía no convierte la consulta y escritura en una operación atómica entre servicios. Esa protección corresponde al cuarto cambio propuesto.

El contenedor de logística se reconstruyó y reinició con esta corrección; se confirmó el inicio de Spring en el puerto 8082. Los demás servicios y volúmenes se conservaron.

## Corrección aplicada: estados finales y errores controlados

`Entregada` y `Vencida` ahora tienen una lista vacía de estados futuros, en lugar de `null`. Las transiciones inválidas generan un error de negocio que la API de donaciones devuelve como **409** con un mensaje descriptivo. La validación de la donación segmentada consulta el estado reconstruido desde el historial: antes usaba el campo temporal `estadoActual`, que queda vacío al recargar desde la base y permitía saltear la validación. El historial se ordena por fecha e identificador para resolver empates de fecha de forma determinista.

Se ejecutó `mvnw.cmd -B -pl donantes-service -am verify`: **53 tests sin fallos ni errores**. Incluyen persistencia/recarga, conservación del historial, transiciones válidas y respuesta HTTP 409. Se reconstruyó y reinició únicamente donantes-service.

También se creó un segmento sintético y se avanzó por el ciclo válido hasta `Entregada` mediante la API local. Los seis intentos posteriores de marcarlo listo, en traslado, en depósito, fallido, replanificado o nuevamente entregado devolvieron **409**; después de cada uno, el readback siguió mostrando `Entregada`. [Evidencia HTTP](./estado-final-api.json). El fixture lleva el prefijo `QAESTADOFINAL` y permanece disponible para inspección. No se repararon automáticamente datos históricos que ya hubieran quedado inconsistentes antes de la corrección.
