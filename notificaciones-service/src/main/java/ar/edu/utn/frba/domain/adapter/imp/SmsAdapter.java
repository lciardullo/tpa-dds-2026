package ar.edu.utn.frba.domain.adapter.imp;

import ar.edu.utn.frba.domain.adapter.NotificacionTelefonoAdapter;
import ar.edu.utn.frba.domain.notificacion.Notificacion;
import com.twilio.rest.api.v2010.account.MessageCreator;

public class SmsAdapter implements NotificacionTelefonoAdapter {

    private final TwilioSender twilioSender = new TwilioSender();

    @Override
    public void init() {
        twilioSender.init();
    }

    @Override
    public MessageCreator createMessage(Notificacion notificacion) {
        return twilioSender.createSmsMessage(notificacion);
    }

    @Override
    public void enviarNotificacion(Notificacion notificacion) {
        init();
        createMessage(notificacion).create();
    }
}
