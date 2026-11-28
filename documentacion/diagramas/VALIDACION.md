# Validación de los diagramas

Revisión del 21/11/2026. La evidencia se refiere a los HTML generados y a los hashes de [validacion.json](validacion.json). No acredita el funcionamiento de un servidor desplegado.

| Diagrama | Validación determinista | Navegador | Revisión visual |
|---|---|---|---|
| [servicios.html](servicios.html) | 9/9 showcase; 0 errores y 0 advertencias | Aprobado | Aprobada en capturas |
| [entrega.html](entrega.html) | 9/9 showcase; 0 errores y 0 advertencias | Aprobado | Aprobada en capturas |

## Alcance

- Composición, flechas, separación de etiquetas, ausencia de cruces y legibilidad comprobadas por Archify.
- Chrome verificó contención en 1440×900, 1600×1000, 1920×1080 y 2048×1320, en temas claro y oscuro, sin desbordamiento horizontal ni vertical.
- Revisión visual de capturas de cada diagrama en 1440×900 oscuro y 2048×1320 claro: etiquetas completas, recorrido comprensible y controles dentro de la pantalla.
- Una ronda de corrección de altura para adaptar los artefactos a la pantalla; los JSON finales no se editaron después de su validación y entrega.
- Los controles fijos del visor usan inglés como fallback; el contenido de los diagramas está en español.

## Evidencia

- [Comprobante del navegador: servicios](servicios.visual-check.json)
- [Capturas de servicios](servicios.visual-check.html)
- [Comprobante del navegador: entrega](entrega.visual-check.json)
- [Capturas de entrega](entrega.visual-check.html)

## Alcance de los modelos Mermaid

Los bloques Mermaid de la guía se revisaron contra los modelos y los contratos enlazados. No forman parte de los nueve controles de Archify ni de las capturas de sus HTML. Las vistas de clases son conceptuales y las secuencias simplifican la concurrencia real.
