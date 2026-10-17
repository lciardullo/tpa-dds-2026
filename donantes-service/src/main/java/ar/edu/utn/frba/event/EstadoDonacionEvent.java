package ar.edu.utn.frba.event;

import java.time.Instant;

public record EstadoDonacionEvent(String eventoId, Long segmentoId, long version, String estado, Instant ocurridoEn, String detalleNotificacion) {
    public EstadoDonacionEvent(String eventoId, Long segmentoId, long version, String estado, Instant ocurridoEn) {
        this(eventoId, segmentoId, version, estado, ocurridoEn, null);
    }
}
