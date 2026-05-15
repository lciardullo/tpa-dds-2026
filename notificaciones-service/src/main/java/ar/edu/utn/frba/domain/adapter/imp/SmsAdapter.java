package ar.edu.utn.frba.domain.adapter.imp;

import ar.edu.utn.frba.domain.adapter.NotificacionTelefonoAdapter;
import ar.edu.utn.frba.domain.notificacion.Notificacion;

public class SmsAdapter implements NotificacionTelefonoAdapter {
    @Override
    public void enviarNotificacion(Notificacion notificacion) {
        System.out.println("Enviando notificacion por sms");
    }
}
