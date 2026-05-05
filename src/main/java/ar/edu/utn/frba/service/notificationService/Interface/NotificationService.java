package ar.edu.utn.frba.service.notificationService.Interface;

import ar.edu.utn.frba.domain.notificacion.MedioContacto;
import ar.edu.utn.frba.domain.notificacion.Notificacion;
import ar.edu.utn.frba.dtos.notification.NotificationCreateRequest;

public interface NotificationService {
    Notificacion crearNotificacion(NotificationCreateRequest request);

    void enviarNotificacion(Notificacion notificacion);
}
