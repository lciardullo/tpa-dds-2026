# Entrega N6: cobertura de necesidades

Las necesidades muestran cantidades solicitadas, recibidas y pendientes, porcentaje cubierto y estado abierta/satisfecha. Se consultan desde el portal de la entidad (listado y resumen) y desde las entidades beneficiarias del portal donante, identificando la organización solicitante.

## Asignación y recepción

El ranking incluye las necesidades compatibles y abiertas de cada entidad. Administración elige la necesidad concreta al confirmar la asignación; el backend comprueba nuevamente entidad, subcategoría, cobertura y pertenencia al ranking. Los dos algoritmos excluyen necesidades satisfechas. Para los clientes anteriores que solo envían la entidad, el backend acepta la asignación únicamente cuando existe una sola necesidad compatible abierta.

Confirmar una entrega imputa la cantidad total del segmento a su necesidad. La asignación y el inicio del viaje no cuentan como bienes recibidos. Pendiente = máximo entre cero y solicitada menos recibida; cobertura = recibida / solicitada, limitada visualmente al 100%. Si se reciben más bienes que el objetivo, la cantidad recibida conserva el excedente.

El cambio de estado y la imputación se guardan en la misma transacción SQL, con bloqueo del segmento y de la necesidad. Las versiones de eventos y la cantidad ya imputada evitan contar dos veces un reintento. Una entrega puesta en revisión revierte su aporte; resolverla como entregada lo vuelve a imputar. Los endpoints internos anteriores de entrega y regreso al depósito también actualizan la cobertura.

## Períodos recurrentes

Los períodos siguen el calendario de Argentina (`America/Argentina/Buenos_Aires`): diario a medianoche, semanal desde el lunes, mensual desde el día 1 y anual desde el 1 de enero. Cada período demanda nuevamente el objetivo completo; el saldo anterior no se acumula. Una recepción atrasada o la revisión de una recepción anterior no altera la cantidad del período vigente.

La renovación automática consulta solo necesidades vencidas, con un índice por tipo y próxima renovación, y procesa hasta 200 por ejecución. Su intervalo se configura con `necesidades.renovacion.interval-ms` (60.000 ms por defecto). La lectura y la confirmación de entregas consideran el período actual aunque el scheduler todavía no haya procesado esa fila. Las extraordinarias conservan su cobertura y no se renuevan.

## Validación y compatibilidad

El dominio rechaza cantidades nulas, no positivas, infinitas o NaN, descripciones vacías y recurrentes sin frecuencia. La misma regla se aplica al alta y a la edición; los errores de necesidades responden HTTP 400. La frecuencia de una necesidad ya registrada se conserva para no reinterpretar recepciones anteriores.

Se agregan columnas a `necesidad` y `donacion_segmentada`; la configuración local existente utiliza Hibernate `ddl-auto=update`. Las donaciones anteriores a N6 conservan sus estados y entidades. No se inventa una relación con una necesidad para entregas históricas: si el segmento no tiene necesidad vinculada, no se lo imputa. Sus datos históricos requieren una conciliación explícita antes de usarlos como cobertura.

## Guion de comprobación

1. Crear una extraordinaria de 30 sillas y una recurrente de 100 paquetes semanales desde una entidad. Ver recibidas 0, pendientes 30/100 y cobertura 0%.
2. Registrar una donación de 6 sillas; ejecutar el ranking y elegir la extraordinaria. La asignación mantiene pendientes 30.
3. Planificar, iniciar y confirmar la recepción desde la entidad. Esperar el consumo del evento: recibidas 6, pendientes 24 y cobertura 20%. Comprobar los mismos datos desde el portal donante.
4. Repetir el evento o reintentar la confirmación: el aporte permanece en 6. Poner la entrega en revisión y comprobar la reversión; resolverla como entregada y comprobar que vuelve a 6.
5. Completar las 24 restantes: estado satisfecha, pendientes 0, cobertura 100% y ausencia del pedido en futuras selecciones.
6. Recibir una donación para la recurrente. En el siguiente período vuelve a demandar 100 sin intervención de la entidad. Una recepción atrasada del período anterior no cubre el nuevo.
7. Enviar cantidad negativa o descripción vacía directamente a la API autenticada: HTTP 400 y ninguna necesidad inválida guardada.

Las pruebas nuevas se concentran en cobertura persistida, duplicados, reversión, propiedad, satisfacción, renovación y recepciones atrasadas. Se adaptan las pruebas existentes de asignación y aislamiento para verificar el nuevo contrato.

Validación del 07/11/2026: `./mvnw.cmd -B verify` completó los ocho módulos, con 380 casos reportados (376 ejecutados sin fallos y 4 omitidos). Después de simplificar los DTO y ajustar la carga de datos se volvió a ejecutar `verify` para donantes y frontend con sus dependencias: 236 casos, cero fallos y un caso omitido. También pasaron las 17 pruebas JavaScript existentes y la comprobación de sintaxis de `admin-asignaciones.js`. El fragmento real de cobertura se renderizó con Thymeleaf y se inspeccionó en navegador con ejemplos de cobertura parcial y total. No se desplegaron cambios ni se modificaron datos del entorno compartido.

## Cierre de los demás flujos autorizados

- Los incentivos se registran al quedar entregado cada segmento. La marca del segmento y su evento en outbox se confirman juntos; un reintento o una resolución posterior de revisión no otorga de nuevo el mismo aporte. La asignación ya no incrementa métricas ni misiones. Los eventos antiguos de estado `REGISTRADA` que lleguen pendientes no otorgan incentivos.
- El historial mensual consulta recepciones exitosas persistidas, agrupadas por donante y mes, para los últimos seis meses. Incluye meses con cero recepciones y muestra un aviso si el servicio no responde. Los contadores mensuales usan la fecha del evento, incluso si llega atrasado. El historial no infiere entregas a partir de asignaciones antiguas.
- Los bienes con fecha pasada se rechazan al crear o editar la donación, antes de guardar el lote. El formulario identifica el número del bien y la API comprueba la misma regla con la fecha de Argentina.
- Una entrega fallida genera un aviso para administración con ID de segmento y motivo. La bandeja compartida está en `/admin/notificaciones` y permite marcar sus avisos como leídos. Con `ADMIN_NOTIFICACIONES_EMAIL` configurado también se utiliza el envío por correo y sus reintentos; sin esa configuración el aviso queda disponible en el portal, sin simular un envío externo.
- El mensaje al donante incluye agradecimiento y un enlace absoluto al comprobante dentro de sus donaciones. El acceso exige sesión y conserva la protección existente de las fotos privadas.

Se mantienen fuera de esta ampliación el panel del chofer, la publicación social y la importación masiva, según el alcance solicitado. Tampoco se alteraron sus archivos.

Validación de la ampliación: `./mvnw.cmd -B verify` completó los ocho módulos con 385 casos reportados, 381 ejecutados sin fallos y 4 omitidos. Las pruebas verifican recepción repetida, emisión única por segmento, misión/insignia/categoría e historial persistidos, rechazo de lote vencido sin escrituras parciales y aviso administrativo durable sin envío externo cuando su canal es el portal. El gráfico se renderizó con el template real y se inspeccionó en navegador. No se enviaron correos reales ni se desplegaron cambios en el entorno compartido.
