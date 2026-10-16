-- Ejecutar con donantes-service detenido, antes de desplegar la restriccion unica.
-- Conserva el menor id por categoria/nombre y reasigna todas sus referencias.
USE donatrack_donaciones;
START TRANSACTION;
CREATE TEMPORARY TABLE subcategorias_unificadas AS
SELECT s.id AS duplicado_id, grupos.conservado_id
FROM subcategoria s
JOIN (
    SELECT categoria_id, nombre, MIN(id) AS conservado_id
    FROM subcategoria
    GROUP BY categoria_id, nombre
) grupos ON grupos.categoria_id = s.categoria_id AND grupos.nombre = s.nombre
WHERE s.id <> grupos.conservado_id;

UPDATE bien_donado b JOIN subcategorias_unificadas u ON b.subcategoria_id = u.duplicado_id
SET b.subcategoria_id = u.conservado_id;
UPDATE donacion_segmentada d JOIN subcategorias_unificadas u ON d.subcategoria_id = u.duplicado_id
SET d.subcategoria_id = u.conservado_id;
UPDATE necesidad n JOIN subcategorias_unificadas u ON n.subcategoria_id = u.duplicado_id
SET n.subcategoria_id = u.conservado_id;
DELETE s FROM subcategoria s JOIN subcategorias_unificadas u ON s.id = u.duplicado_id;
SELECT COUNT(*) AS subcategorias_unificadas FROM subcategorias_unificadas;
DROP TEMPORARY TABLE subcategorias_unificadas;
COMMIT;
