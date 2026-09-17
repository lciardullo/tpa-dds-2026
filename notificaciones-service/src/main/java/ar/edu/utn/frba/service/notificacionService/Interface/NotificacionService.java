package ar.edu.utn.frba.service.notificacionService.Interface;


import ar.edu.utn.frba.domain.notificacion.Notificacion;

import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import java.util.List;

public interface NotificacionService {

        Notificacion crearNotificacion(NotificationCreateRequest request);
        void enviarNotificacion(Notificacion notificacion);
        List<Notificacion> listarTodas();
        List<Notificacion> listarPorDestinatario(String destinatarioId);
        public Notificacion marcarComoLeida(String id);
}
