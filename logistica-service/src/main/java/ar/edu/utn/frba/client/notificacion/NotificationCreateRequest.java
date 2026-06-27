package ar.edu.utn.frba.client.notificacion;


import ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto;

public record NotificationCreateRequest(
        String idExterno,
        String nombre,
        MedioContacto medioContacto,
        String tipo,
        String detalle
) {
}
