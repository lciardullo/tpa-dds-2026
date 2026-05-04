package ar.edu.utn.frba.service.notificationService.Interface;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.notificacion.Notificacion;

public interface NotificationService {
    Notificacion crearNotificacion(String idExterno, String nombre, String mensaje, MedioContacto medioContacto);

    void enviarNotificacion(Notificacion notificacion);

    void notificarPersonaDonanteVeinteDiasSinInteraccion(String idExterno, String nombre, MedioContacto medioContacto);

    void notificarEntidadBeneficiariaSeAsignaDonacion(String idExterno, String nombre, MedioContacto medioContacto);

    void notificarPersonaDonanteAsignoDonacion(String idExterno, String nombre, MedioContacto medioContacto);

    void notificarPersonaDonanteCumpliMision(String idExterno, String nombre, MedioContacto medioContacto);

    void notificarPersonaDonanteCambioCategoria(String idExterno, String nombre, MedioContacto medioContacto);
}
