package ar.edu.utn.frba.domain.notificacion;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Notificador {

    private NotiSender notiSender;

    public Notificador(NotiSender notiSender) {
        this.notiSender = notiSender;
    }

    public void notificar(Notificacion notificacion) {
        notiSender.enviarNotificacion(notificacion);
    }

    public Notificacion crearNotificacion(Destinatario destinatario, String mensaje, MedioContacto medio) {
        return null;
    }
}
