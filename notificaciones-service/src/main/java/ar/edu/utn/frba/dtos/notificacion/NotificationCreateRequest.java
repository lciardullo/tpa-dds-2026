package ar.edu.utn.frba.dtos.notificacion;

import ar.edu.utn.frba.domain.enumeracion.TipoNotificacion;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public record NotificationCreateRequest(
    String idExterno,
    String nombre,
    MedioContacto medioContacto,
    TipoNotificacion tipo,
    String detalle,
    String credencialesCifradas
) {
    public NotificationCreateRequest(String idExterno, String nombre, MedioContacto medioContacto, TipoNotificacion tipo, String detalle) {
        this(idExterno, nombre, medioContacto, tipo, detalle, null);
    }
    @Override public String toString() { return "NotificationCreateRequest[tipo=" + tipo + "]"; }
}
