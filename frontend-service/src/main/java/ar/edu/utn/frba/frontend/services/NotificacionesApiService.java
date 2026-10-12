package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DestinatarioDTO;
import ar.edu.utn.frba.frontend.dto.NotificacionDTO;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificacionesApiService {

    private final WebApiCallerService apiCaller;
    private final String notificacionesServiceUrl;

    public NotificacionesApiService(
            WebApiCallerService apiCaller,
            @Value("${services.notificaciones.base-url}") String notificacionesServiceUrl) {
        this.apiCaller = apiCaller;
        this.notificacionesServiceUrl = notificacionesServiceUrl;
    }

    public List<DestinatarioDTO> obtenerDestinatarios() {
        List<DestinatarioDTO> response = apiCaller.getList(
                notificacionesServiceUrl + "/api/destinatarios", DestinatarioDTO.class);
        return response != null ? response : List.of();
    }

    // destinatarioId es el id propio de notificaciones-service (no el del donante o la entidad).
    public List<NotificacionDTO> obtenerPorDestinatario(String destinatarioId) {
        List<NotificacionDTO> response = apiCaller.getList(
                notificacionesServiceUrl + "/api/v1/notificaciones/destinatario/" + destinatarioId, NotificacionDTO.class);
        return response != null ? response : List.of();
    }

    public void marcarComoLeida(String notificacionId) {
        // NotificacionesVistaService solo pasa IDs obtenidos del destinatario de la sesión.
        apiCaller.patchDelPortal(
                notificacionesServiceUrl + "/api/v1/notificaciones/" + notificacionId + "/leida", null, Void.class);
    }
}
