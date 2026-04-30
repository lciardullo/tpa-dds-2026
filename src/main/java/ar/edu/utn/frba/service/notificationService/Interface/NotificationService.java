package ar.edu.utn.frba.service.notificationService.Interface;

import ar.edu.utn.frba.domain.notificacion.MedioContacto;

public interface NotificationService {
    void crearNotificacion(String idExterno, String nombre, String mensaje, MedioContacto medioContacto);

    void notificarPersonaDonanteVeinteDiasSinInteraccion(String idExterno, String nombre, MedioContacto medioContacto);

    void notificarEntidadBeneficiariaSeAsignaDonacion(String idExterno, String nombre, MedioContacto medioContacto);

    void notificarPersonaDonanteAsignoDonacion(String idExterno, String nombre, MedioContacto medioContacto);

    void notificarPersonaDonanteCumpliMision(String idExterno, String nombre, MedioContacto medioContacto);

    void notificarPersonaDonanteCambioCategoria(String idExterno, String nombre, MedioContacto medioContacto);
}
