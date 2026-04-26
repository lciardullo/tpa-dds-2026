package ar.edu.utn.frba.service.notificationService.imp;

import ar.edu.utn.frba.domain.notificacion.*;
import ar.edu.utn.frba.service.notificationService.Interface.NotificationService;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class NotificationServiceImp implements NotificationService {

    public NotificationServiceImp() {}

    public void CrearNotificacion(String idExterno, String nombre, String mensaje, MedioContacto medioContacto){
        NotiSender notiSender = new NotiSender();
        Notificador notificador = new Notificador(notiSender);
        Destinatario destinatario = new Destinatario(idExterno, nombre);

        Notificacion notificacion = notificador.crearNotificacion(destinatario, mensaje, medioContacto);

        notificador.notificar(notificacion);
    }

    public void notificarPersonaDonanteVeinteDiasSinInteraccion(String idExterno, String nombre, MedioContacto medioContacto) {
        ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.of("es")); // Consultar de donde se puede obtener el idioma
        String mensaje = MessageFormat.format(
            messages.getString("notificacion.mensaje.donante.veinteDiasSinInteraccion"),
            nombre
        );
        CrearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    public void notificarEntidadBeneficiariaSeAsignaDonacion(String idExterno, String nombre, MedioContacto medioContacto){
        ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.of("es")); // Consultar de donde se puede obtener el idioma
        String mensaje = MessageFormat.format(
                messages.getString("notificacion.mensaje.entidadBeneficiaria.asignoDonacion"),
                nombre
        );
        CrearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    public void notificarPersonaDonanteAsignoDonacion(String idExterno, String nombre, MedioContacto medioContacto){
        ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.of("es")); // Consultar de donde se puede obtener el idioma
        String mensaje = MessageFormat.format(
                messages.getString("notificacion.mensaje.donante.asignoDonacion"),
                nombre
        );
        CrearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    public void notificarPersonaDonanteCumpliMision(String idExterno, String nombre, MedioContacto medioContacto){
        ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.of("es")); // Consultar de donde se puede obtener el idioma
        String mensaje = MessageFormat.format(
                messages.getString("notificacion.mensaje.donante.cumplioMision"),
                nombre
        );
        CrearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    public void notificarPersonaDonanteCambioCategiria(String idExterno, String nombre, MedioContacto medioContacto){
        ResourceBundle messages = ResourceBundle.getBundle("messages", Locale.of("es")); // Consultar de donde se puede obtener el idioma
        String mensaje = MessageFormat.format(
                messages.getString("notificacion.mensaje.donante.cambioCategoria"),
                nombre
        );
        CrearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }
}
