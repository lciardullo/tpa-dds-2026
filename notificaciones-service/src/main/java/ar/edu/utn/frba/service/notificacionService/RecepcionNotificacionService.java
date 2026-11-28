package ar.edu.utn.frba.service.notificacionService;

import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.repositories.notificacion.Interface.NotificacionRepository;
import ar.edu.utn.frba.service.notificacionService.Interface.NotificacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecepcionNotificacionService {
    private final NotificacionRepository repository;
    private final NotificacionService service;
    public RecepcionNotificacionService(NotificacionRepository repository, NotificacionService service) {
        this.repository = repository; this.service = service;
    }
    @Transactional
    public void recibir(String eventoId, NotificationCreateRequest request) {
        if (eventoId == null || eventoId.isBlank() || eventoId.length() > 128)
            throw new IllegalArgumentException("El mensaje debe tener un identificador estable");
        if (repository.findByEventoId(eventoId).isPresent()) return;
        var notificacion = service.crearNotificacion(request);
        notificacion.setEventoId(eventoId);
        notificacion.setTraceParent(ar.edu.utn.frba.observability.TraceContext.capture());
        repository.saveAndFlush(notificacion);
    }
}
