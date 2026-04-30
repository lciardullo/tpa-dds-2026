package ar.edu.utn.frba.service.notificationService.imp;

import ar.edu.utn.frba.domain.notificacion.*;
import ar.edu.utn.frba.service.notificationService.Interface.NotificationService;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public class NotificationServiceImp implements NotificationService {

    private final Notificador notificador;
    private final ResourceBundle messages;

    public NotificationServiceImp() {
        NotiSender notiSender = new NotiSender();
        this.notificador = new Notificador(notiSender);
        this.messages = ResourceBundle.getBundle("messages", Locale.of("es"));
    }

    @Override
    public void crearNotificacion(String idExterno, String nombre, String mensaje, MedioContacto medioContacto) {
        Destinatario destinatario = new Destinatario(idExterno, nombre);

        Notificacion notificacion =
                notificador.crearNotificacion(destinatario, mensaje, medioContacto);

        notificador.notificar(notificacion);
    }

    @Override
    public void notificarPersonaDonanteVeinteDiasSinInteraccion(String idExterno, String nombre, MedioContacto medioContacto) {
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.donante.veinteDiasSinInteraccion",
                nombre
        );
        crearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    @Override
    public void notificarEntidadBeneficiariaSeAsignaDonacion(String idExterno, String nombre, MedioContacto medioContacto){
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.entidadBeneficiaria.asignoDonacion",
                nombre
        );
        crearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    @Override
    public void notificarPersonaDonanteAsignoDonacion(String idExterno, String nombre, MedioContacto medioContacto){
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.donante.asignoDonacion",
                nombre
        );

        crearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    @Override
    public void notificarPersonaDonanteCumpliMision(String idExterno, String nombre, MedioContacto medioContacto){
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.donante.cumplioMision",
                nombre
        );
        crearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    @Override
    public void notificarPersonaDonanteCambioCategoria(String idExterno, String nombre, MedioContacto medioContacto){
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.donante.cambioCategoria",
                nombre
        );

        crearNotificacion(idExterno, nombre, mensaje, medioContacto);
    }

    private String obtenerMensaje(String clave, String nombre) {
        return MessageFormat.format(
                messages.getString(clave),
                nombre
        );
    }
}
