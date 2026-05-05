package ar.edu.utn.frba.dtos.notification;

import ar.edu.utn.frba.domain.enumeracion.TipoNotificacion;
import ar.edu.utn.frba.domain.notificacion.MedioContacto;

public record NotificationCreateRequest(
        String idExterno,
        String nombre,
        MedioContacto medioContacto,
        TipoNotificacion tipo
) {}
