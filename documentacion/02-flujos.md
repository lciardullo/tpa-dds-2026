# Cómo funciona el sistema

[Índice](README.md) · [Secuencias y estados](diagramas/README.md)

## 1. Inicio de sesión y selección de rol

El navegador envía el formulario a `frontend-service`. Spring Security valida CSRF y el proveedor de autenticación consulta Auth. Auth verifica la contraseña BCrypt y emite un access token de 15 minutos y un refresh token de 7 días. El portal conserva esos tokens en su sesión de servidor y entrega al navegador una cookie de sesión.

El rol activo determina el panel: `/admin`, `/donante` o `/beneficiaria`. Una cuenta puede tener perfiles de donante y entidad; “Operar como” permite seleccionar uno de los roles ya otorgados. No concede permisos nuevos. El cambio afecta la sesión y sus pestañas.

Antes de las llamadas de negocio, `TokenRelayFilter` agrega el bearer del usuario y puede renovar credenciales cerca de su vencimiento. Los backends verifican el JWT y sus permisos. Si el backend rechaza la sesión, el portal maneja el rechazo mediante su interceptor.

Un usuario anónimo que abre una ruta protegida va al login. Un donante que visita mediante GET/HEAD una ruta administrativa ve una página 404. Las escrituras rechazadas y otros permisos insuficientes conservan su manejo 403; un formulario vencido tiene un mensaje específico.

## 2. Registro y vinculación de perfiles

Auth y Donantes poseen datos distintos. El portal coordina la creación del perfil y de la cuenta mediante sus servicios; no existe una transacción distribuida que abarque ambas bases.

Una cuenta por email puede vincular un perfil donante y uno de entidad. Para agregar el segundo perfil desde administración se verifica la contraseña vigente y se conserva la identidad de la cuenta. Las cuentas ADMIN/SERVICE no se vinculan mediante este flujo. El alta del perfil informa a Incentivos mediante eventos durables cuando corresponde.

## 3. Importación de donantes por CSV

Administración carga el archivo en el portal. El trabajo queda asociado a su sesión y avanza en lotes de hasta 500 filas. Por lote se validan cuentas, se guardan perfiles en Donantes y se crean/actualizan cuentas en Auth.

Donantes precarga coincidencias y utiliza escritura por lotes. Si un intento falla por datos de una fila, se revierte y se aíslan rechazos. Auth calcula hashes fuera de la transacción, usando hasta 8 trabajadores por defecto, y mantiene BCrypt con costo 10. Las cuentas existentes conservan contraseñas y roles.

Cada fila mantiene sus datos de reintento para no generar otra contraseña al repetir la operación. El frontend confirma contadores tras recibir la respuesta del lote. La descarga de credenciales pertenece a la sesión administradora. No es un job autónomo que sobreviva a perder esa sesión o reiniciar el frontend.

La importación mide validación, perfiles, cuentas, lotes y duración total. El contexto de traza se guarda con el trabajo para correlacionar sus pedidos sucesivos.

Fuente: [ImportacionCsvService](../frontend-service/src/main/java/ar/edu/utn/frba/frontend/services/ImportacionCsvService.java) y [benchmark](../benchmarks/importacion-10000.json).

## 4. Necesidades y recepción de donaciones

La entidad declara necesidades por subcategoría y cantidad. Una necesidad extraordinaria queda satisfecha al cubrir su objetivo; una recurrente renueva su demanda según el período. Las fechas de cobertura y renovación utilizan la zona del dominio `America/Argentina/Buenos_Aires`.

Administración registra una donación con bienes. El servicio valida sus atributos, crea la donación y la segmenta por subcategoría, unidad y, cuando la categoría lo requiere, estado del artículo y fecha de vencimiento. Una donación original puede producir varios segmentos independientes. La carga y sus segmentos se guardan dentro del límite transaccional SQL.

Se rechazan bienes con vencimiento inválido y cantidades inválidas. La foto del bien y las fotos que acreditan la recepción son conceptos separados.

Fuente: [Segmentador](../donantes-service/src/main/java/ar/edu/utn/frba/domain/donacion/Segmentador.java) y [DonacionServiceImp](../donantes-service/src/main/java/ar/edu/utn/frba/service/donacionService/imp/DonacionServiceImp.java).

## 5. Matchmaking y asignación

El sistema calcula candidatos con estrategias de compatibilidad semántica o prioridad de entidades subatendidas. Administración revisa el ranking y confirma el destino; calcular el ranking no equivale a concretar la asignación.

La asignación debe indicar una necesidad abierta de la entidad y subcategoría correctas. El segmento conserva esa referencia para imputar lo efectivamente recibido. Los avisos al donante y a la entidad se registran para publicación diferida.

La cobertura aumenta al procesarse una entrega, no al reservar su destino. Si se revierte una recepción, se ajusta la imputación previa sin contar dos veces. Los segmentos históricos sin necesidad vinculada no reciben una vinculación inventada.

Fuente: [CoberturaNecesidadesService](../donantes-service/src/main/java/ar/edu/utn/frba/service/entidadService/imp/CoberturaNecesidadesService.java).

## 6. Planificación de rutas

Logística reúne entregas pendientes y camiones con sus capacidades. Adapta los datos al contrato del planificador externo y registra una solicitud con su `requestId` y contexto de observabilidad.

El proveedor puede responder en otro momento. El sistema consulta su estado y también recibe callbacks. Ambos caminos convergen en el procesamiento del resultado; una toma de la solicitud evita materializaciones concurrentes del mismo resultado. Si el procesamiento falla, se libera esa toma para poder reintentar.

Un resultado exitoso se adapta, se materializa en rutas/entregas y se registra. Los estados que deban llegar a Donantes se guardan como pendientes dentro de los documentos de entrega. Si el resultado no contiene rutas válidas, no se deben interpretar “solicitud recibida” y “ruta disponible” como lo mismo.

Fuente: [ProcesamientoResultadoPlanificacionService](../logistica-service/src/main/java/ar/edu/utn/frba/service/planificacion/ProcesamientoResultadoPlanificacionService.java).

## 7. Inicio, entrega y confirmación

Al iniciar una ruta se comprueban las condiciones del recorrido, del camión y del chofer. La ruta pasa a `EN_CURSO` y las entregas correspondientes a `EN_RUTA`. Logística registra los cambios para que Donantes refleje el traslado y genere los avisos pertinentes.

La entidad puede confirmar la recepción y cargar hasta cuatro fotos admitidas por el flujo. También puede autorizar su publicación. Una entrega registrada como realizada y una recepción confirmada por la entidad son datos diferentes; el código contempla confirmación directa durante el recorrido y confirmación posterior.

La entrega y su estado pendiente se persisten en MongoDB. Un dispatcher publica el evento con identidad, versión y contexto de traza. Donantes bloquea el segmento, ignora duplicados/estados anteriores y, en una transacción local, actualiza estado, cobertura y trabajo de incentivos/notificaciones. Las vistas de los distintos servicios pueden mostrar brevemente estados diferentes mientras se procesa la cola.

Al recibir por primera vez el estado entregado de un segmento asignado, Donantes registra el evento de incentivo y la marca `entregaIncentivada` en la misma transacción. La unidad incentivada es el segmento: no debe confundirse con una donación original completa.

Fuente: [RutaServiceImp](../logistica-service/src/main/java/ar/edu/utn/frba/service/rutaService/imp/RutaServiceImp.java), [EstadoLogisticaProcessor](../donantes-service/src/main/java/ar/edu/utn/frba/service/eventos/EstadoLogisticaProcessor.java) e [IncentivosEntregaService](../donantes-service/src/main/java/ar/edu/utn/frba/service/eventos/IncentivosEntregaService.java).

## 8. Entregas fallidas y revisión

Una entrega fallida exige motivo y una decisión de replanificación. Puede quedar `FALLIDA` o `REPLANIFICABLE`; una no recibida puede requerir revisión de administración. El regreso al depósito y la vuelta a pendiente son acciones controladas, no un cambio libre de texto.

Las notificaciones del incidente y el historial permiten reconstruir lo sucedido. La administración puede operar estos casos desde rutas. **Todavía no existe un panel propio de chofer con login y autoservicio equivalente.**

## 9. Ubicación y mapa

Traccar Client envía la posición al puerto 5055 de Traccar. Un dispositivo se vincula al camión mediante su identificador único. Traccar reenvía la posición a `POST /api/v1/logistica/monitoreo/traccar`, autenticado como servicio.

Logística valida la asociación y mantiene ubicación y antigüedad del reporte. El frontend consulta su backend periódicamente, aproximadamente cada cinco segundos, y actualiza el mapa sin recargar la página. El mecanismo actual es **polling HTTP**, no WebSocket.

Donantes y entidades ven sus entregas habilitadas en rutas en curso. La landing pública muestra los casos de entrega que corresponden y las fotos autorizadas; no expone el recorrido privado por el hecho de ser pública. El enlace de seguimiento exige autenticación y conduce al mapa del rol activo.

Fuente: [guía de Traccar](../README.md#seguimiento-gps-con-traccar-en-docker) y [portal-mapa.js](../frontend-service/src/main/resources/static/js/portal-mapa.js).

## 10. Incentivos y difusión

Incentivos consume eventos de perfiles y donaciones, actualiza sus datos y evalúa misiones, insignias y categorías. El ranking mensual tiene ejecución programada y las operaciones disponibles en su API permiten preparar la demostración.

Los avisos por misión/categoría se publican mediante su outbox de notificaciones. La difusión a Discord es otra integración: `POST /publicaciones/insignia` llama a n8n y espera confirmación del proveedor. **La obtención de una insignia no llama automáticamente a ese endpoint.** El servicio automático existente solo registra un log y no sustituye la integración real.

El workflow actual publica un mensaje de texto. No debe afirmarse que ya publica automáticamente la imagen de la insignia. Una respuesta perdida tras aceptar Discord el mensaje puede provocar duplicación si se reintenta manualmente.

## 11. Recepción y envío de notificaciones

RabbitMQ entrega los avisos a Notificaciones. La recepción guarda trabajo durable y el dispatcher realiza el envío posterior mediante la estrategia correspondiente: email, SMS o WhatsApp. Las credenciales temporales de bienvenida se protegen mientras están pendientes y no se imprimen en logs.

Que un evento haya sido publicado, que una notificación esté guardada y que el proveedor haya aceptado el envío son hitos diferentes. Para la demostración se debe comprobar también la recepción en el canal real configurado.

## Tareas programadas relevantes

| Tarea | Configuración observada |
|---|---|
| Cálculo de asignaciones | Cron diario a las 02:00; interpretar zona según la configuración de ejecución. |
| Evaluación de inactividad | Cada 5 minutos. |
| Renovación de necesidades | Delay configurable, 60 segundos por defecto; fecha del período en zona del dominio. |
| Outbox de incentivos en Donantes | Delay configurable, 3 segundos por defecto. |
| Estados logísticos pendientes | Delay configurable, 1 segundo por defecto. |
| Envío de notificaciones | Delay configurable, 3 segundos por defecto. |
| Ranking mensual | Cron a las 00:00 del primer día de cada mes; sin zona explícita en la anotación. |

Los cron que no declaran zona dependen de la JVM/configuración de ejecución. Para una demo conviene usar mecanismos a demanda existentes o configurar intervalos adecuados, sin modificar los datos históricos de producción.
