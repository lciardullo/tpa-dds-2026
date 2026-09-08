-- Ejecutar una sola vez sobre la base MySQL existente, antes de desplegar esta version.
-- La migracion se detiene si hay segmentadas sin una donacion valida: resolver esos datos
-- primero evita perder registros o crear una relacion inconsistente.

ALTER TABLE donacion_segmentada
    ADD CONSTRAINT fk_donacion_segmentada_donacion
    FOREIGN KEY (donacion_id) REFERENCES donacion (id);

ALTER TABLE donacion_segmentada
    DROP COLUMN donante_id;
