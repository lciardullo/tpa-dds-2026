package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.notification.NotificationCreateRequest;
import ar.edu.utn.frba.service.notificationService.Interface.NotificationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notificaciones")
public class NotificacionController {

    private final NotificationService notificationService;

    public NotificacionController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void crearNotificacion(@RequestBody NotificationCreateRequest request) {
        notificationService.crearNotificacion(request);
    }
}
