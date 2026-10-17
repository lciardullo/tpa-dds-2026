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
