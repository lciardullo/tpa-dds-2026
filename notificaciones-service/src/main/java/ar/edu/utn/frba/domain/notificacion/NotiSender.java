package ar.edu.utn.frba.domain.notificacion;

import ar.edu.utn.frba.domain.adapter.imp.SmsAdapter;
import ar.edu.utn.frba.domain.adapter.imp.WhatsappAdapter;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class NotiSender {

    private Map<TipoMedio, IEstrategiaNotificacion> estrategiasNotificacion;

    public NotiSender() {
        this.estrategiasNotificacion = new HashMap<>();

        estrategiasNotificacion.put(TipoMedio.EMAIL, new EstrategiaNotificacionMail());
        estrategiasNotificacion.put(TipoMedio.WHATSAPP, new EstrategiaNotificacionTelefono(new WhatsappAdapter()));
        estrategiasNotificacion.put(TipoMedio.TELEFONO, new EstrategiaNotificacionTelefono(new SmsAdapter()));
    }

    public void enviarNotificacion(Notificacion notificacion){
        TipoMedio tipo = notificacion.getMedio().getTipo();
        IEstrategiaNotificacion estrategia = estrategiasNotificacion.get(tipo);
        estrategia.enviarNotificacion(notificacion);
    }
}
