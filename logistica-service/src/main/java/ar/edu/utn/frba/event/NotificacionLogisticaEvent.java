package ar.edu.utn.frba.event;

import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;

public record NotificacionLogisticaEvent(
        String idExterno,
        String nombre,
        MedioContacto medioContacto,
        String tipo,
        String detalle
) {
}
