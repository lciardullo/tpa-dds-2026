# Referencia histórica de decisiones

Las explicaciones siguientes se conservan como antecedentes. La justificación
de la implementación actual, sus consecuencias y sus límites se encuentra en
[Decisiones de diseño](documentacion/03-decisiones.md). El seguimiento GPS actual
integra Traccar; no se limita a la simulación descrita en versiones anteriores.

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

## Algoritmos

Basamos nuestro diseño en el patrón strategy, porque podemos contar con múltiples estrategias de búsqueda de candidatos con posibilidad de incorporar nuevos algoritmos en el futuro. Este diseño nos permite abstraer cada algoritmo en una clase independiente que implementa una interfaz común. 
También, contamos con el 'SelectorDeAsignaciones' como componente coordinador. Esta clase cuenta con una colección de algoritmos de asignación, que los combina y busca un resultado en común entre ellos. Este selector de aplicaciones puede ser ejecutado a demanda o también de forma asincrónica programada en horarios de baja carga operativa.


## Incentivos

El modulo de incentivos se apoyo en la entidad `Donante` como agregado principal del perfil de gamificacion. Ahi se concentran las metricas acumuladas, las donaciones procesadas, el progreso de misiones, las insignias y la categoria actual. La idea fue que el estado del perfil viva junto y pueda recalcularse a partir de eventos de donacion o cumplimiento de misiones.

Las misiones se modelaron como catalogo y como progreso individual. Esto separa la definicion de una mision de la ejecucion de cada donante. `ProgresoMision` guarda el avance concreto, mientras que `Mision` encapsula la regla de actualizacion. Esa separacion permite tener misiones heterogeneas sin convertir el servicio en una cadena de `if`.

La categoria del donante se resolvio como dato derivado y no como dato manual. `Donante.recalcularCategoria()` calcula `COLABORADOR`, `SOSTENEDOR` o `TRANSFORMADOR` a partir de la cantidad de misiones completadas. La justificacion de este enfoque es que la categoria debe depender del comportamiento real del donante y mantenerse consistente con su historial, no de una actualizacion externa arbitraria.

Cuando la categoria cambia, la capa de aplicacion persiste el nuevo estado y dispara la notificacion correspondiente. Ese corte entre dominio y aplicacion se mantuvo para que la regla de negocio quede en el agregado y los efectos laterales, como notificar, queden afuera.

Ademas, el servicio implementa rankings mensuales e historicos. El ranking mensual prioriza misiones cumplidas en el periodo y usa el nombre como desempate. El ranking historico incorpora impacto acumulado como criterio adicional. Esto responde a dos objetivos distintos: medir rendimiento reciente y reconocer trayectoria sostenida.

## Ciclo de vida

Decidimos utilizar un patrón State, porque el comportamiento de la donación (a qué estado puede pasar y qué acciones tiene permitidas) depende estrictamente del estado en el que se encuentre actualmente. Este patrón nos permite que la transición entre estados sea automática y controlada por las propias clases de estado expertas. Al delegar la lógica de validación en cada clase concreta, evitamos el uso exesivo de ifs o switchs.

## Logistica - monitoreo de ubicaciones

Para el monitoreo de camiones se eligio la alternativa de aplicacion movil del chofer, simulada mediante un contrato REST. La aplicacion externa reporta periodicamente `camionId`, `latitud`, `longitud`, `velocidadKmh` y `fechaHora` al endpoint de monitoreo del Servicio de Logistica.

El backend valida que el camion exista, que se encuentre activo, que la latitud se encuentre entre -90 y 90, que la longitud se encuentre entre -180 y 180 y que la velocidad no sea negativa. Luego registra la ubicacion recibida como `UbicacionCamion`, permitiendo consultar la ultima posicion de cada camion o las ultimas posiciones disponibles para el dashboard.

No se implementa una integracion real con un dispositivo GPS fisico, ya que para esta entrega alcanza con definir y demostrar como llegaria la informacion al sistema. La fuente de datos queda desacoplada del dominio: a futuro podria reemplazarse la app movil por un GPS dedicado mientras respete el mismo contrato de reporte de ubicacion.

## Pregunta de discusion - Entrega 3

**¿La precision y confiabilidad de dispositivos GPS dedicados justifican su costo frente a la flexibilidad y menor inversion de una app movil para el seguimiento de camiones?**

Para el alcance actual de DonaTrack, no se justifica integrar dispositivos GPS dedicados. La aplicacion movil del chofer ofrece menor costo, menor complejidad operativa y suficiente precision para informar el avance de una entrega solidaria en tiempo real. Ademas, permite validar rapidamente el flujo funcional sin depender de hardware, instalaciones fisicas ni proveedores especificos.

Los GPS dedicados podrian ser convenientes en un escenario de mayor escala, con flota numerosa, recorridos criticos, necesidad de trazabilidad continua independiente del chofer o mayores exigencias de auditoria. Sin embargo, para esta etapa conviene priorizar una integracion flexible basada en API, dejando el contrato preparado para que la fuente de ubicacion pueda cambiar en el futuro sin afectar el dominio principal.
