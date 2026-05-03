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

    @PostMapping("/donantes/sin-interaccion")
    @ResponseStatus(HttpStatus.CREATED)
    public void notificarPersonaDonanteVeinteDiasSinInteraccion(@RequestBody NotificationCreateRequest request) {
        notificationService.notificarPersonaDonanteVeinteDiasSinInteraccion(
                request.idExterno(),
                request.nombre(),
                request.medioContacto()
        );
    }

    @PostMapping("/entidades/donacion-asignada")
    @ResponseStatus(HttpStatus.CREATED)
    public void notificarEntidadBeneficiariaSeAsignaDonacion(@RequestBody NotificationCreateRequest request) {
        notificationService.notificarEntidadBeneficiariaSeAsignaDonacion(
                request.idExterno(),
                request.nombre(),
                request.medioContacto()
        );
    }

    @PostMapping("/donantes/donacion-asignada")
    @ResponseStatus(HttpStatus.CREATED)
    public void notificarPersonaDonanteAsignoDonacion(@RequestBody NotificationCreateRequest request) {
        notificationService.notificarPersonaDonanteAsignoDonacion(
                request.idExterno(),
                request.nombre(),
                request.medioContacto()
        );
    }

    @PostMapping("/donantes/mision-cumplida")
    @ResponseStatus(HttpStatus.CREATED)
    public void notificarPersonaDonanteCumpliMision(@RequestBody NotificationCreateRequest request) {
        notificationService.notificarPersonaDonanteCumpliMision(
                request.idExterno(),
                request.nombre(),
                request.medioContacto()
        );
    }

    @PostMapping("/donantes/cambio-categoria")
    @ResponseStatus(HttpStatus.CREATED)
    public void notificarPersonaDonanteCambioCategoria(@RequestBody NotificationCreateRequest request) {
        notificationService.notificarPersonaDonanteCambioCategoria(
                request.idExterno(),
                request.nombre(),
                request.medioContacto()
        );
    }
}
