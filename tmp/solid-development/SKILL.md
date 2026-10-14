---
name: solid-development
description: Aplicar SOLID al crear, modificar o refactorizar código en cualquier proyecto del usuario, respetando sus convenciones y evitando abstracciones innecesarias. Usar en tareas de programación, no para operaciones sin cambios de código.
---

# Desarrollo con SOLID

Aplicar estos criterios durante la implementación, no solo como revisión final. Ajustar el diseño al tamaño del problema y mantener las convenciones existentes del proyecto.

- **Responsabilidad única:** separar reglas de negocio, transporte, persistencia y coordinación cuando tengan motivos distintos para cambiar. Los controllers, listeners y publishers deben delegar las reglas en servicios apropiados.
- **Abierto/cerrado:** introducir puntos de extensión cuando existan variantes reales o una necesidad concreta de reemplazar comportamiento. No crear jerarquías para casos hipotéticos.
- **Sustitución:** las implementaciones deben preservar el contrato de su abstracción, incluidas validaciones, errores, efectos y garantías transaccionales. No ocultar fallos que el contrato necesita informar.
- **Segregación de interfaces:** definir contratos pequeños alrededor de capacidades que sus consumidores necesitan. Evitar interfaces que obliguen a implementar métodos ajenos a una responsabilidad.
- **Inversión de dependencias:** las reglas del negocio deben depender de contratos para las integraciones reemplazables, con dependencias inyectadas. Evitar que el dominio conozca HTTP, RabbitMQ, detalles de ORM o credenciales de infraestructura.

Antes de cambiar código, localizar las responsabilidades y convenciones relevantes. Preferir reutilizar contratos existentes sobre agregar capas o clases por cumplir una fórmula.

Al integrar servicios, separar el evento, su publicación, el consumo y la operación de negocio. Definir explícitamente las garantías de entrega, idempotencia y persistencia que necesita el caso; un retorno exitoso no debe ocultar trabajo perdido.

Verificar comportamiento observable y errores relevantes. Revisar que cada nueva abstracción tenga una razón concreta para existir, que las dependencias tengan una dirección clara y que el cambio conserve los contratos de los consumidores existentes.
