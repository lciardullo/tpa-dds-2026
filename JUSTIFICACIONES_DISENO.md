# Links de documentacion

- [README del proyecto](C:\Users\Lucas\OneDrive\Escritorio\Repo\2026-tpa-mi-no-grupo-23-1\README.md)
- [Arquitectura general](C:\Users\Lucas\OneDrive\Escritorio\Repo\2026-tpa-mi-no-grupo-23-1\DiagramaUML\arquitectura.md)
- [Coleccion Postman](C:\Users\Lucas\OneDrive\Escritorio\Repo\2026-tpa-mi-no-grupo-23-1\postman\donatrack-completo.postman_collection.json)
- Swagger `donantes-service`: `http://localhost:<puerto-donantes>/swagger-ui/index.html`
- Swagger `incentivos-service`: `http://localhost:<puerto-incentivos>/swagger-ui/index.html`
- Swagger `notificaciones-service`: `http://localhost:<puerto-notificaciones>/swagger-ui/index.html`

# Justificaciones de diseño

## Notificaciones

El modulo de notificaciones se planteo con una separacion entre creacion del mensaje y envio efectivo. `NotificacionServiceImp` resuelve el tipo de notificacion a partir de `TipoNotificacion`, toma la clave de mensaje adecuada y arma el texto final usando `ResourceBundle` y `MessageFormat`. Con esto el contenido queda desacoplado del codigo y puede mantenerse desde `messages.properties`, `messages_es.properties` y `messages_en.properties`.

La entrega del mensaje se resolvio con `NotiSender`, que delega segun `TipoMedio` a una estrategia concreta. Email usa `MailAdapter`, telefono usa `SmsAdapter` y WhatsApp usa `WhatsappAdapter`. Esta decision evita condicionales distribuidos por todo el servicio y permite agregar nuevos medios sin reescribir la logica de negocio.

Tambien se agrego el evento `DONANTE_CAMBIO_CATEGORIA` dentro de `TipoNotificacion`, para cubrir un caso de incentivos que nace en otro bounded context pero se comunica por este servicio. La idea fue centralizar todos los mensajes salientes en un mismo punto, en vez de construir textos ad hoc desde cada modulo consumidor.

## Algoritmos

La asignacion de donaciones se estructuro alrededor de la interfaz `AlgoritmoDeAsignacion`. Eso permite que cada criterio se implemente como una pieza independiente y reusable. Hoy existen dos algoritmos principales:

- `AlgoritmoCompatibilidadSemantica`, que prioriza entidades cuyas necesidades coinciden con la subcategoria del bien donado.
- `AlgoritmoPrioridadSubAtendidos`, que favorece entidades con menor nivel de cobertura o atencion reciente.

Encima de esos algoritmos se definio `SelectorDeAsignaciones`, que resuelve que ejecutar segun `TipoAlgoritmoAsignacion`. Si se pide `TODOS`, corre ambos, deduplica resultados y calcula coincidencias. Si varias estrategias coinciden en una misma entidad, esa coincidencia se usa como una senal fuerte de recomendacion. Si no hay interseccion, el selector unifica candidatos para no perder cobertura.

Este enfoque tiene dos ventajas de diseno. Primero, hace extensible el matchmaking: agregar un algoritmo nuevo no obliga a reescribir el resto del flujo. Segundo, permite exponer por API no solo una entidad final sugerida, sino tambien el ranking por algoritmo, lo que mejora trazabilidad y explicabilidad.

## Incentivos

El modulo de incentivos se apoyo en la entidad `Donante` como agregado principal del perfil de gamificacion. Ahi se concentran las metricas acumuladas, las donaciones procesadas, el progreso de misiones, las insignias y la categoria actual. La idea fue que el estado del perfil viva junto y pueda recalcularse a partir de eventos de donacion o cumplimiento de misiones.

Las misiones se modelaron como catalogo y como progreso individual. Esto separa la definicion de una mision de la ejecucion de cada donante. `ProgresoMision` guarda el avance concreto, mientras que `Mision` encapsula la regla de actualizacion. Esa separacion permite tener misiones heterogeneas sin convertir el servicio en una cadena de `if`.

La categoria del donante se resolvio como dato derivado y no como dato manual. `Donante.recalcularCategoria()` calcula `COLABORADOR`, `SOSTENEDOR` o `TRANSFORMADOR` a partir de la cantidad de misiones completadas. La justificacion de este enfoque es que la categoria debe depender del comportamiento real del donante y mantenerse consistente con su historial, no de una actualizacion externa arbitraria.

Cuando la categoria cambia, la capa de aplicacion persiste el nuevo estado y dispara la notificacion correspondiente. Ese corte entre dominio y aplicacion se mantuvo para que la regla de negocio quede en el agregado y los efectos laterales, como notificar, queden afuera.

Ademas, el servicio implementa rankings mensuales e historicos. El ranking mensual prioriza misiones cumplidas en el periodo y usa el nombre como desempate. El ranking historico incorpora impacto acumulado como criterio adicional. Esto responde a dos objetivos distintos: medir rendimiento reciente y reconocer trayectoria sostenida.
