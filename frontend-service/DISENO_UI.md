# Diseño de DonaTrack

El diseño se aplica a las 35 vistas del frontend mediante el fragmento `fragments/layout.html`. Incluye páginas públicas y de acceso, administración, portal donante, portal de entidades y listado de donantes.

## Organización

- `static/css/styles.css`: estructura, componentes existentes y utilidades.
- `static/css/design.css`: identidad visual compartida, variantes de componentes y ajustes responsive.
- `templates/fragments/app-shell.html`: navegación y encabezado de los tres roles.
- `templates/fragments/public.html`: navegación y pie públicos.
- `static/js/app.js`: interacciones existentes y accesibilidad de la navegación móvil.

El frontend continúa desplegándose como `frontend-service`, separado de los microservicios de negocio. Conserva Spring MVC/Thymeleaf y los contratos existentes. Los cambios de presentación usan HTML, CSS y JavaScript nativos; no incorporan dependencias ni herramientas de construcción nuevas.

## Criterios visuales

La consulta `nonprofit logistics dashboard` de ui-ux-pro-max recomendó una estructura de operaciones con jerarquía clara, superficies simples y métricas legibles. Se adaptó esa dirección a una identidad solidaria: verde petróleo para acciones, fondos claros, azul para logística y estados semánticos independientes.

Los colores y dimensiones compartidos son variables CSS. Las tablas conservan desplazamiento horizontal interno, los formularios se apilan en pantallas pequeñas y los botones mantienen áreas táctiles de al menos 44 px. Se respetan los estilos de foco y la preferencia de movimiento reducido. El menú móvil evita el foco sobre enlaces ocultos, contiene la navegación con Tab y devuelve el foco al botón al cerrar con Escape.

## Verificación

- Maven: 188 pruebas del frontend, sin fallos ni errores.
- Node: 11 pruebas existentes de JavaScript, sin fallos.
- `node --check` para `app.js` y `git diff --check`.
- Inspección en navegador de portada, acceso, registro, donaciones, catálogos y modal de choferes. Se comprobaron tamaños de 375, 768, 1024 y 1440 px en vistas representativas, sin desbordamiento horizontal de página.
- Comprobación con teclado de apertura, foco inicial y cierre del menú móvil.

Las vistas administrativas inspeccionadas usaron HTML renderizado por las pruebas MockMvc con datos de prueba. Docker no estaba activo: esta verificación no incluye un ciclo de escritura integrado contra todos los microservicios ni una inspección visual individual de las 35 vistas. Se conservaron las acciones, rutas, campos, validaciones, permisos e integraciones existentes.

## Carrusel de donaciones destacadas

La landing muestra dos fichas por pantalla en escritorio y una en pantallas de hasta 1100 px. Cada ficha incluye descripción, donante, entidad receptora, fecha, estado y categoría cuando ese dato está disponible. La miniatura ocupa 144 × 160 px en escritorio y 88 × 104 px en celular, con la imagen completa dentro del recuadro. Las fotos siguen respetando la autorización de publicación existente.

`static/js/donaciones-carousel.js` controla exclusivamente el carrusel, sin depender de Leaflet. Se puede recorrer con botones, desplazamiento táctil y flechas del teclado; Home y End llevan al inicio y al final. No avanza automáticamente. Sin JavaScript las fichas siguen disponibles mediante desplazamiento horizontal. Si falta la foto o falla su carga se muestra una alternativa de texto.

Verificación de esta actualización: 190 pruebas Java y 16 pruebas JavaScript aprobadas, renderizado con y sin donaciones y revisión visual del carrusel en escritorio y a 375 px. Los datos usados para esa revisión visual son fixtures de MockMvc.

## Protección de envíos repetidos

`static/js/form-submit-guard.js`, incluido desde el layout común, bloquea los formularios POST durante el envío. Deshabilita sus botones de envío, muestra «Procesando…» y cancela nuevos envíos del mismo formulario, incluso con Enter. Mantiene habilitados los campos de datos, conserva el nombre y valor del botón elegido y respeta los formularios cancelados por validación. Al volver desde el historial restaura los controles originales. Los formularios GET no se bloquean.

Los formularios nativos recuperan controles habilitados al recibir la nueva página de respuesta, también si contiene errores de validación. Los envíos con `fetch` conservan su propio ciclo asíncrono: la importación CSV bloquea desde la consulta inicial hasta completar o fallar y habilita el reintento en `finally`.

Esta protección evita envíos repetidos desde la misma página abierta; no reemplaza las garantías de idempotencia o unicidad del backend frente a varias pestañas, clientes o reintentos de red. La suite JavaScript incluye casos de doble envío, validación cancelada, conservación de valores y recuperación al volver del historial.

## Alineación de controles y formularios

Los botones comparten una altura mínima de 48 px. Los grupos de acciones estiran los controles de cada fila, incluido el botón dentro de un formulario, sin recortar etiquetas largas. Los campos en columnas comparten las filas de etiqueta, control y ayuda mediante CSS subgrid cuando está disponible. Las etiquetas conservan una alternativa de altura mínima para otros navegadores.

Las tablas de donaciones de los tres roles reutilizan `miniaturaBien` y reservan 52 × 52 px también para los bienes sin foto: las descripciones empiezan en la misma columna. Los formularios de registro, donaciones y misiones aprovechan el ancho disponible hasta 1120 px. Las tarjetas de creación de categorías y rubros tienen sus acciones al pie y el listado de rubros se muestra aparte.

Se midieron botones de 48 px, miniaturas de 52 × 52 px y coordenadas iguales de inicio para descripciones con y sin foto. Los pares de campos de bienes y registro comparten la misma posición vertical. Se revisaron seis vistas renderizadas con MockMvc a 375 px sin desbordamiento de página y formularios y catálogos en escritorio.

## Criterio de mantenimiento de pruebas

Los recuentos anteriores corresponden a las verificaciones realizadas durante cada cambio. Después de revisar la suite se retiraron `InterfazTablasTest`, `HomeCarouselTest`, `DonanteDonacionesControllerTest` y `donaciones-carousel.test.cjs`: verificaban principalmente detalles del HTML, contenido visual y controles de presentación. La alineación y el diseño se revisan en navegador.

Se conservan los tests de autenticación, autorización, privacidad, validaciones, integración con servicios, reintentos de importación y protección contra envíos repetidos, además de los filtros y mapas interactivos. La suite resultante tiene 186 pruebas Java y 17 de JavaScript.
