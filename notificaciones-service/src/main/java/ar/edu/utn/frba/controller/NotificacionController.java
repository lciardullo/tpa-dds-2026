package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.domain.notificacion.Notificacion;
import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.dtos.notificacion.NotificationDTO;
import ar.edu.utn.frba.service.notificacionService.Interface.NotificacionService;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notificaciones")
public class NotificacionController {

    private static final Logger log = LoggerFactory.getLogger(NotificacionController.class);

    private final NotificacionService notificacionService;

    public NotificacionController(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

//    @PostMapping
//    public ResponseEntity<Notificacion> crear(@RequestBody NotificationCreateRequest request) {
//        Notificacion creada = notificacionService.crearNotificacion(request);
//        notificacionService.enviarNotificacion(creada);
//        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
//    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public NotificationDTO crear(@RequestBody NotificationCreateRequest request) {
        Notificacion notificacion = notificacionService.crearNotificacion(request);

        try {
            notificacionService.enviarNotificacion(notificacion);
        } catch (Exception e) {
            log.warn("Notificación {} creada pero no se pudo enviar: {}", notificacion.getId(), e.getMessage());
        }

        return NotificationDTO.from(notificacion);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Notificacion> listarTodas() {
        return notificacionService.listarTodas();
    }

    @GetMapping("/destinatario/{destinatarioId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public List<Notificacion> listarPorDestinatario(@PathVariable String destinatarioId) {
        return notificacionService.listarPorDestinatario(destinatarioId);
    }
    @PatchMapping("/{id}/leida")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public ResponseEntity<NotificationDTO> marcarComoLeida(@PathVariable String id) {
        Notificacion notificacion = notificacionService.marcarComoLeida(id);
        return ResponseEntity.ok(NotificationDTO.from(notificacion));
    }
}
