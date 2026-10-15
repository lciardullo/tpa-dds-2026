package ar.edu.utn.frba.event.notificaciones;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import tools.jackson.databind.ObjectMapper;

@Service
public class NotificacionOutbox {
    private final NotificacionOutboxRepository repository;
    private final ObjectMapper mapper;
    public NotificacionOutbox(NotificacionOutboxRepository repository, ObjectMapper mapper) {
        this.repository = repository; this.mapper = mapper;
    }
    @Transactional(propagation = Propagation.MANDATORY)
    public void guardar(String routingKey, Object evento) {
        repository.save(new NotificacionOutboxEntry(routingKey, mapper.writeValueAsString(evento)));
    }
}
