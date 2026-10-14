# Verificación de UI y permisos — Entrega 5

Fecha: 11/10/2026. Entorno: Docker Compose local, frontend en http://localhost:8085.

Una respuesta HTTP 200 prueba que se puede abrir una pantalla, pero no que sus botones guarden datos ni que los eventos se entreguen. Por eso se distingue la implementación encontrada, las pruebas realizadas y los flujos pendientes.

## Resultado por requerimiento

| Nº | Requerimiento | Resultado y evidencia |
|---|---|---|
| 1 | Landing pública, propósito, destacadas, acceso y legal | **Parcial.** Existen propósito, enlaces a login/registro, legal y mapa. Se corrigió la lectura interna para visitantes sin login y el filtro de destacadas del último mes. Las imágenes son de relleno; no hay galería de fotos reales. |
| 2 | Mapa público de entregadas con detalles | **Parcial.** Leaflet y detalles están implementados, pero `LandingApiService` asigna coordenadas de ejemplo porque el DTO de logística no expone las reales. No aprobar como mapa real de entregas. |
| 3 | Registro de donantes y beneficiarias | **Alta administrativa implementada para ambos.** Donantes y entidades se registran con perfil y cuenta desde el panel admin. El alta de entidades se probó de punta a punta, incluido login y perfil asociado. El registro público sigue incompleto: intenta crear perfiles en endpoints protegidos y no crea cuentas; falta definir si solicita aprobación o realiza el alta directamente. |
| 4 | Login de los tres roles | **Implementado y acceso verificado por rol.** El username debe coincidir con el email del perfil para asociar los datos. Una cuenta sin perfil puede autenticarse, pero muestra el aviso y listas vacías. |
| 5 | Filtrar donaciones propias por estado/categoría/subcategorías | **Parcial.** Se filtra por donante de la sesión y hay filtros por estado, categoría y una subcategoría. Faltan selección de varias subcategorías y estados reales de traslado/entrega; actualmente se deduce depósito/asignación/vencimiento. |
| 6 | Navegar entidades beneficiarias | **Implementado.** Listado de entidades accesible en `/donante/entidades`. |
| 7 | Misiones e insignias para persona humana | **Implementado; falta prueba de un ciclo real completo.** Se consultan métricas, misiones e insignias del UUID del donante. La pantalla es accesible. Las pruebas de incentivos pasan; una pantalla vacía no demuestra cumplimiento de una misión. |
| 8 | Notificaciones al donante por asignación, misión, categoría y recepción | **Implementado en servicios; verificación integrada pendiente.** Existen eventos de asignación, misión cumplida, cambio de categoría y entrega exitosa. El portal consulta su destinatario. Se corrigió marcar como leídas; una prueba comprueba que no se marcan avisos ajenos. Falta completar un ciclo real con RabbitMQ y comprobar los cuatro avisos. |
| 9 | Mapa de entregas activas del donante | **Implementado; prueba con rutas activas pendiente.** Filtra entregas por UUID del donante, ruta `EN_CURSO` y entrega `EN_RUTA`; utiliza ubicación y reporte reales de los camiones. Acceso al mapa corregido. Necesita ruta y reportes GPS para comprobar los marcadores. |
| 10 | Registrar necesidades materiales | **Implementado y probado en Docker para una necesidad extraordinaria.** El servidor toma la entidad de la sesión, no del formulario. Se corrigieron permisos de escritura y del catálogo. El BFF escribe con su credencial interna; el backend acepta `SERVICE` para esta operación. Hay prueba de que el ID usado es el de la sesión. La variante recurrente todavía requiere prueba integrada. |
| 11 | Ver estado de donaciones asignadas a la entidad | **Implementado con limitación.** Filtra por entidad y combina asignación con estado de entrega. La asociación con logística es por donación original, no por el ID de cada segmento; debe probarse con una donación segmentada para varias entidades. |
| 12 | Confirmar recepción y cargar fotos | **Parcial.** Se corrigió el permiso de confirmación y se valida que la entrega vaya a la entidad de la sesión. Hay pruebas para recepción propia y rechazo de una ajena. No existe carga/persistencia de fotos. |
| 13 | Notificaciones de asignación y recepción a la entidad | **Implementado en servicios; verificación integrada pendiente.** El portal filtra por destinatario propio. Falta generar una asignación y recepción reales y comprobar ambos avisos. |
| 14 | Mapa de entregas activas de la entidad | **Implementado; prueba con rutas activas pendiente.** Filtra por entidad beneficiaria, ruta activa y estado de entrega. Muestra camion y última actualización cuando existen reportes GPS. |
| 15 | Admin registra donantes y donaciones recibidas | **Implementado.** Alta de donante con cuenta y registro de donación vinculada al donante. Se corrigió el acceso para `ADMIN`, incluso sin permisos adicionales. Las pruebas del formulario verifican vencimiento/estado requeridos y evitan POST inválidos. Falta una prueba integrada de alta y donación completa nueva. |
| 16 | Admin actualiza donaciones vencidas | **No cumple como acción persistida.** El listado deduce vencimiento por fecha; el JavaScript de marcado solo cambia la fila y muestra un mensaje, sin guardar el estado. |
| 17 | Admin selecciona entidad según algoritmos | **Implementado.** El listado usa los IDs y estados de las donaciones segmentadas. El modal ejecuta los dos algoritmos, muestra rankings y coincidencias y permite elegir solamente candidatos de la selección final. Confirmar guarda la entidad y recarga el listado. Se verificó persistencia y recarga con H2, rechazo de una segunda asignación y protección por rol y CSRF en el frontend. Falta probar el ciclo en Docker con RabbitMQ e incentivos reales. |
| 18 | Admin administra camiones | **Implementado y CRUD probado en Docker.** Crear/editar/eliminar envían operaciones reales desde el frontend; se comprobó la persistencia de cada operación con un camión temporal. Se corrigió autorización para el rol `ADMIN` sin depender de `GESTIONAR_CAMIONES`. No confundir el selector de estado simulado del JS con una actualización persistida. |
| 19 | Ranking mensual e historial | **Implementado; depende de rankings generados.** Pantalla, selección de mes, generación y consulta de meses anteriores existen. Se corrigió lectura por `ADMIN`. Un mes inexistente produce error del servicio y el frontend muestra ausencia de ranking. Falta verificar historial con meses realmente generados. |
| 20 | Importar CSV >10.000 filas y otorgar usuarios | **No cumple.** La pantalla y el JS simulan un resultado fijo de 20.412 filas. No hay envío del archivo desde esta UI ni creación masiva de cuentas Auth. Los tests del importador de dominio no prueban este requerimiento de UI/usuarios. |

## Correcciones de permisos aplicadas

- El rol `ADMIN` permite administrar donantes, donaciones y camiones, ejecutar selección/asignación y leer rankings. Se conservan permisos específicos para otros usuarios autorizados.
- Las lecturas del portal usan la credencial del BFF y los servicios del frontend filtran por perfil/destinatario de la sesión.
- Las escrituras internas son métodos explícitos: necesidades de la entidad actual, recepción validada y lectura de notificaciones propias. Las escrituras generales siguen usando el JWT del usuario.
- Crear necesidades desde el BFF requiere sesión de entidad; una persona donante o un visitante no pueden usar ese método.
- Las lecturas de backend aceptan `ENTIDAD` junto con el nombre anterior `ENTIDAD_BENEFICIARIA`. El frontend local usa `ENTIDAD` como rol configurado.
- La landing consulta servicios con una credencial interna y publica únicamente los datos reducidos por `LandingApiService`.

## Pruebas automatizadas

`./mvnw.cmd -B verify` pasó para los ocho módulos: 160 tests, sin fallos ni errores. Después de los cambios finales se volvió a ejecutar `verify` para donantes, incentivos, logística y frontend, con sus dependencias: también pasó; frontend tiene 69 tests.

Pruebas nuevas: autorización de llamadas internas, rechazo de escrituras anónimas/de donantes para necesidades, confirmación propia y rechazo de recepción ajena, uso de entidad de la sesión, notificaciones limitadas al destinatario y destacadas limitadas al último mes. Se mantienen las pruebas previas de sesión, login, refresh, CSRF y formularios.

## Pruebas con Docker

35 verificaciones con resultado esperado, incluidas denegaciones intencionales:

| Sesión | Verificaciones |
|---|---|
| Pública | `/`, `/legal`, `/login`, `/registro`: HTTP 200. Esto no aprueba el POST de registro. |
| ADMIN sin permisos adicionales | 11 pantallas: HTTP 200. Crear/editar/eliminar camión desde formularios con CSRF: los cambios se comprobaron en backend. |
| DONANTE asociado a perfil | 6 pantallas: HTTP 200. Paneles admin y beneficiaria: HTTP 403 esperado. |
| ENTIDAD asociada a perfil | 6 pantallas: HTTP 200. Paneles admin y donante: HTTP 403 esperado. Registro de necesidad extraordinaria: confirmado. |

Se crearon cuentas temporales y una entidad de prueba; se eliminaron al terminar, junto con su necesidad y el camión temporal. El perfil donante existente se utilizó únicamente para lecturas. Los servicios modificados se reconstruyeron y quedaron levantados.

No se realizó una inspección visual exhaustiva ni un ciclo logístico real con entregas/fotos/eventos. Los límites correspondientes figuran en cada requerimiento.

## Qué probar para cerrar la entrega

1. Definir y completar el registro público. El alta administrativa de beneficiarias con cuenta ya está implementada y probada.
2. Alta de una persona humana, una jurídica y una entidad; login y asociación de cada perfil.
3. Crear donación con varios bienes y segmentos. Consultar filtros y verificar que otra cuenta no ve sus donaciones.
4. Registrar necesidades para dos entidades y comprobar que cada entidad administra las propias. **Hoy el listado de necesidades muestra todas porque la respuesta no trae la entidad propietaria.**
5. Probar la asignación ya conectada desde el modal con Docker; comprobar avisos de donante y entidad y procesamiento en incentivos.
6. Crear/iniciar ruta, reportar posiciones de camion y observar ambos mapas con dos usuarios distintos.
7. Confirmar recepción, guardar fotos, comprobar estado final, mapa público y notificaciones. La carga de fotos y las coordenadas públicas todavía faltan.
8. Completar una misión y subir de categoría; comprobar insignia y los dos avisos.
9. Generar rankings de dos meses y comprobar consulta e historial.
10. Conectar importación al backend/Auth y probar un CSV real de más de 10.000 filas, duplicados, errores y reintentos. No tomar el resultado simulado como evidencia.

Los cambios permanecen en el workspace. Este informe no certifica los flujos que requieren implementaciones faltantes o datos de un ciclo de entrega completo.

## Alta administrativa de entidades — actualización

Disponible en `/admin/entidades/registrar` y en el menú **Registrar entidad**. El formulario pide razón social, email, teléfono, dirección, contraseña y confirmación. Guarda la entidad y crea una cuenta con rol `ENTIDAD`; el usuario es el email normalizado. Solo el rol `ADMIN` puede abrir/enviar el formulario y crear la cuenta en Auth.

Se validan los campos, coincidencia de contraseñas, mínimo de 12 caracteres, límite BCrypt de 72 bytes y emails duplicados. Los errores conservan los datos del perfil, sin volver a mostrar contraseñas. Si Auth falla después de guardar el perfil, el reintento en la misma sesión conserva el identificador de solicitud y evita repetir el alta del perfil.

Pruebas de auth y frontend pasaron (74 tests de frontend), junto con la integración de Auth que verifica acceso exclusivo de admin, reintentos y login. En Docker se comprobó formulario/menú, error de contraseña, alta exitosa, rol fijo sin posibilidad de crear un admin desde este formulario, login como entidad, vínculo al perfil, seis pantallas de beneficiaria, rechazo del acceso administrativo y rechazo de reenvío duplicado. Los datos temporales se eliminaron.
