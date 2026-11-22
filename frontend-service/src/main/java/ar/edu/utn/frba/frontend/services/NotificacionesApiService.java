package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.NotificacionDTO;
import ar.edu.utn.frba.frontend.dto.Pagina;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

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

    public Pagina<NotificacionDTO> historial(String idExterno, int pagina, int tamanio) {
        return apiCaller.getPagina(WebApiCallerService.pagina(historialUrl(idExterno), pagina, tamanio)
                .build().toUri(), NotificacionDTO.class);
    }

    public int sinLeer(String idExterno) {
        Integer cantidad = apiCaller.get(historialUrl(idExterno) + "/sin-leer", Integer.class);
        return cantidad == null ? 0 : cantidad;
    }

    public void marcarLeidas(String idExterno) {
        String url = historialUrl(idExterno) + "/leidas";
        if ("ADMIN".equals(idExterno)) apiCaller.patchSinBody(url, Void.class);
        else apiCaller.patchDelPortal(url, null, Void.class);
    }

    private String historialUrl(String idExterno) {
        return org.springframework.web.util.UriComponentsBuilder.fromUriString(notificacionesServiceUrl)
                .pathSegment("api", "v1", "notificaciones", "historial", idExterno).build().encode().toUriString();
    }
}
