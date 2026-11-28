# Decisiones de diseño y sus consecuencias

[Índice](README.md)

Estas explicaciones reconstruyen la justificación técnica de la implementación actual. No pretenden ser un registro histórico de cuándo o quién eligió cada alternativa.

## D01. Separación por dominios y persistencia propia

Identidad, donaciones, logística, incentivos y notificaciones evolucionan como aplicaciones distintas. Esto concentra las reglas y permite que una caída de un consumidor asincrónico no obligue a detener todas las escrituras del productor.

El costo es coordinar contratos, duplicar algunos datos de lectura y aceptar consistencia eventual. No hay una transacción ACID entre todas las bases. El despliegue Compose reúne servicios separados, pero no aporta por sí solo descubrimiento dinámico, gateway ni alta disponibilidad.

## D02. MySQL para relaciones de negocio y MongoDB para Logística

Auth, Donantes, Incentivos y Notificaciones usan entidades relacionadas y transacciones JPA. Logística usa documentos Morphia para rutas, entregas y solicitudes. Los estados pendientes se incorporan al documento de entrega para persistir juntos el cambio y el trabajo a publicar.

La consecuencia es mantener dos modelos de persistencia, controles de concurrencia distintos y referencias entre dominios por identificador. Una actualización de varios documentos Mongo no debe suponerse atómica por el hecho de que un guardado individual lo sea.

## D03. Portal con sesión de servidor y JWT hacia APIs

Thymeleaf simplifica los formularios y la navegación por roles. El navegador conserva la cookie; los tokens permanecen en la sesión del portal. Los servicios siguen validando JWT por solicitud.

Se reduce la exposición de tokens al JavaScript del navegador, a cambio de mantener estado en el frontend. Reiniciar esa instancia invalida sus sesiones; escalar varias réplicas requiere resolver afinidad o un almacén compartido. El trabajo de importación asociado a la sesión tiene la misma limitación.

## D04. REST para comandos y GraphQL para consultas

Las altas, transiciones y operaciones administrativas tienen endpoints HTTP explícitos. GraphQL en Donantes permite filtrar segmentos y seleccionar campos sin crear una variante REST por cada combinación.

GraphQL no reemplaza las reglas de autorización: la consulta restringe los datos de un donante a su identidad. Hay paginación con tamaño máximo 100. Seleccionar menos campos en la respuesta no garantiza por sí mismo que SQL seleccione únicamente esas columnas: la eficiencia depende también de la implementación del servicio/repositorio.

No hay implementación gRPC; la alternativa de la entrega se cubre con GraphQL.

## D05. Transactional Outbox e idempotencia

Una escritura de negocio registra el trabajo a publicar en su persistencia local. Un dispatcher posterior envía al broker, espera las confirmaciones que implementa el publisher y marca el resultado. Si falla, el pendiente permanece para reintentar.

En SQL se usan transacciones locales. En Logística, el estado pendiente se guarda con la entrega. Si se acepta el mensaje y el proceso cae antes de marcarlo, se puede publicar de nuevo. Por eso se usan identidades de evento, versiones y marcas de procesamiento: **la outbox no ofrece entrega exactamente una vez**.

Las outboxes transmiten también `traceParent`, lo que permite retomar la traza después de un reinicio o una espera. Ese contexto mejora la observación; no modifica la garantía de negocio.

## D06. Estados de donación como objetos del dominio

Las clases de `estadoDonaciones` expresan los estados y las transiciones permitidas. Esto evita que cada controller interprete por su cuenta una cadena de texto y permite mantener historial.

Logística tiene enums propios para rutas y entregas. El evento traduce el resultado al estado de la donación. Ambos modelos representan problemas distintos: una entrega `REPLANIFICABLE` no es un estado idéntico al de una donación en depósito.

## D07. Estrategias de asignación

`AlgoritmoDeAsignacion` permite variar la forma de ordenar candidatos. La compatibilidad semántica y la atención previa de las entidades son estrategias concretas. `SelectorDeAsignaciones` reúne la selección sin colocar esos algoritmos en el controller.

La elección final sigue siendo de administración. Un ranking es una recomendación; la asignación valida la necesidad concreta para evitar adjudicar a otra entidad/subcategoría o a una demanda ya cubierta.

## D08. Cobertura basada en recepción y períodos

Una reserva no demuestra que la entidad recibió bienes. La cobertura se imputa al entregar, dentro de la transacción que procesa el estado logístico. Se conserva la cantidad y fecha imputadas para ajustar una reversión sin duplicar aportes.

La recurrencia renueva el objetivo del período. Usar la zona horaria del dominio evita que el día de negocio dependa del UTC de la base. La compatibilidad con segmentos anteriores a N6 es explícita: si no hay necesidad vinculada, no se calcula una imputación ficticia.

## D09. Proyección e incentivos por segmento efectivizado

Incentivos recibe los datos que necesita mediante eventos. Donantes marca una entrega incentivada junto a su evento durable para no premiar repetidamente el mismo segmento por retransmisiones.

La consecuencia es que el progreso puede actualizarse después de la respuesta original. La segmentación importa: un lote original con varios segmentos no equivale necesariamente a un único evento de incentivo. Revertir cobertura tampoco implica automáticamente deshacer toda la gamificación histórica.

## D10. Planificación diferida con correlación y toma de trabajo

El planificador externo no tiene por qué resolver en una conexión HTTP corta. Persistir `requestId` permite consultar y recibir callback. Ambos caminos convergen en un procesamiento con toma/liberación de solicitud.

Se evita materializar en paralelo el mismo resultado, pero se debe mantener seguimiento de pendientes y errores. La duración total se mide a partir de la solicitud persistida, sin mantener un span abierto artificialmente durante toda la espera.

## D11. Adapters de proveedores y estrategias de notificación

Los contratos de planificación, donaciones y canales encapsulan el protocolo externo. `NotiSender` selecciona una estrategia por medio y los adapters traducen al proveedor.

El beneficio es concentrar la integración; el límite actual es que algunos adapters/estrategias instancian directamente sus helpers. No todos los puntos son intercambiables mediante inyección. Cualquier refactor debe responder a una necesidad concreta y preservar el comportamiento existente.

## D12. OpenTelemetry compartido y destinos especializados

El agente instrumenta librerías HTTP, AMQP y bases. El aspecto común agrega nombres de operaciones de negocio, resultado y duración. El Collector centraliza el envío a Loki, Tempo y Prometheus; Grafana correlaciona las señales.

El módulo usa una API alineada con el agente y no crea un segundo SDK. Se evitan payloads completos y etiquetas de alta cardinalidad en métricas. Los identificadores individuales pertenecen a atributos de spans/logs. La telemetría es acotada: hay buffers, retención y casos de pérdida; no reemplaza una auditoría durable.

## D13. Monitoreo Docker separado del Compose base

Leer recursos y logs de contenedores requiere acceso al daemon. El overlay opcional usa un proxy que permite rutas GET/HEAD limitadas al proyecto y un exporter de estado. El Compose base no monta el socket.

Montar el socket con `:ro` no convierte la API Docker en una API de solo lectura. El proceso que lo recibe tiene un privilegio relevante; la restricción la implementa el proxy y debe evaluarse en el entorno. El monitoreo del filesystem/PID del host se habilita mediante otro overlay.

## D14. Publicación social mediante n8n

El workflow versionado permite reproducir la publicación sin pasos manuales en el editor. La URL de Discord se inserta al iniciar dentro del contenedor y no se guarda en el JSON del repositorio.

Un webhook ausente o con formato incorrecto hace fallar n8n y bloquea dependencias de Compose. La publicación automática queda pendiente en la base de Incentivos al otorgar la insignia. Un proceso programado la envía a n8n y la marca como publicada cuando recibe confirmación. El endpoint de publicación manual sigue siendo síncrono.

## D15. 404 para navegación administrativa no autorizada

El portal oculta las páginas administrativas a usuarios sin permiso mediante GET/HEAD 404 y ofrece volver al panel. No revela si una ruta administrativa concreta existe.

Esto es una decisión de presentación y respuesta HTTP. La autorización se mantiene en los filtros y backends; esconder menús o mostrar 404 no reemplaza los controles de acceso. CSRF y los rechazos a escrituras conservan su tratamiento específico.

## Fuentes para ampliar

[Seguridad común](../security-commons/src/main/java/ar/edu/utn/frba/security/SecurityCommons.java), [estados](../donantes-service/src/main/java/ar/edu/utn/frba/domain/estadoDonaciones), [estrategias de asignación](../donantes-service/src/main/java/ar/edu/utn/frba/domain/asignacion), [outbox SQL](../donantes-service/src/main/java/ar/edu/utn/frba/event/outbox), [outbox Mongo](../logistica-service/src/main/java/ar/edu/utn/frba/event/outbox), [aspecto de observabilidad](../observability-commons/src/main/java/ar/edu/utn/frba/observability/BusinessOperationAspect.java).
