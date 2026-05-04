package ar.edu.utn.frba.service.notificationService.imp;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.notificacion.*;
import ar.edu.utn.frba.service.notificationService.Interface.NotificationService;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

@Service
public class NotificationServiceImp implements NotificationService {

    private final NotiSender notiSender;
    private final ResourceBundle messages;

    public NotificationServiceImp() {
        this.notiSender = new NotiSender();
        this.messages = ResourceBundle.getBundle("messages", Locale.of("es"));
    }

    @Override
    public Notificacion crearNotificacion(String idExterno, String nombre, String mensaje, MedioContacto medioContacto) {
        Destinatario destinatario = new Destinatario(idExterno, nombre);

        return new Notificacion(destinatario, mensaje, medioContacto);
    }

    @Override
    public void enviarNotificacion(Notificacion notificacion) {
        notiSender.enviarNotificacion(notificacion);
    }

    @Override
    public void notificarPersonaDonanteVeinteDiasSinInteraccion(String idExterno, String nombre, MedioContacto medioContacto) {
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.donante.veinteDiasSinInteraccion",
                nombre
        );
        Notificacion notificacion = crearNotificacion(idExterno, nombre, mensaje, medioContacto);
        enviarNotificacion(notificacion);
    }

    @Override
    public void notificarEntidadBeneficiariaSeAsignaDonacion(String idExterno, String nombre, MedioContacto medioContacto){
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.entidadBeneficiaria.asignoDonacion",
                nombre
        );
        Notificacion notificacion = crearNotificacion(idExterno, nombre, mensaje, medioContacto);
        enviarNotificacion(notificacion);
    }

    @Override
    public void notificarPersonaDonanteAsignoDonacion(String idExterno, String nombre, MedioContacto medioContacto){
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.donante.asignoDonacion",
                nombre
        );

        Notificacion notificacion = crearNotificacion(idExterno, nombre, mensaje, medioContacto);
        enviarNotificacion(notificacion);
    }

    @Override
    public void notificarPersonaDonanteCumpliMision(String idExterno, String nombre, MedioContacto medioContacto){
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.donante.cumplioMision",
                nombre
        );
        Notificacion notificacion = crearNotificacion(idExterno, nombre, mensaje, medioContacto);
        enviarNotificacion(notificacion);
    }

    @Override
    public void notificarPersonaDonanteCambioCategoria(String idExterno, String nombre, MedioContacto medioContacto){
        String mensaje = obtenerMensaje(
                "notificacion.mensaje.donante.cambioCategoria",
                nombre
        );

        Notificacion notificacion = crearNotificacion(idExterno, nombre, mensaje, medioContacto);
        enviarNotificacion(notificacion);
    }

    private String obtenerMensaje(String clave, String nombre) {
        return MessageFormat.format(
                messages.getString(clave),
                nombre
        );
    }
}
