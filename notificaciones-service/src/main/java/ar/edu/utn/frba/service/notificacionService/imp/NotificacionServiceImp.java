package ar.edu.utn.frba.service.notificacionService.imp;

import ar.edu.utn.frba.domain.enumeracion.TipoNotificacion;
import ar.edu.utn.frba.domain.notificacion.*;
import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.service.notificacionService.Interface.NotificacionService;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

@Service
public class NotificacionServiceImp implements NotificacionService {

    private final NotiSender notiSender;
    private final ResourceBundle messages;

    private final Map<TipoNotificacion, String> clavesMensajes = Map.of(
            TipoNotificacion.DONANTE_SIN_INTERACCION, "notificacion.mensaje.donante.veinteDiasSinInteraccion",
            TipoNotificacion.ENTIDAD_DONACION_ASIGNADA, "notificacion.mensaje.entidadBeneficiaria.asignoDonacion",
            TipoNotificacion.DONANTE_DONACION_ASIGNADA, "notificacion.mensaje.donante.asignoDonacion",
            TipoNotificacion.DONANTE_MISION_CUMPLIDA, "notificacion.mensaje.donante.cumplioMision",
            TipoNotificacion.DONANTE_CAMBIO_CATEGORIA, "notificacion.mensaje.donante.cambioCategoria"
    );

    public NotificacionServiceImp() {
        this.notiSender = new NotiSender();
        this.messages = ResourceBundle.getBundle("messages", Locale.of("es"));
    }

    @Override
    public Notificacion crearNotificacion(NotificationCreateRequest request) {
        String mensaje = obtenerMensajeSegunTipo(request.tipo(), request.nombre());

        Destinatario destinatario = new Destinatario(
                request.idExterno(),
                request.nombre()
        );

        return new Notificacion(
                destinatario,
                mensaje,
                request.medioContacto()
        );
    }
    public void enviarNotificacion(Notificacion notificacion) {
        notiSender.enviarNotificacion(notificacion);
    }

    private String obtenerMensajeSegunTipo(TipoNotificacion tipo, String nombre) {
        String clave = clavesMensajes.get(tipo);

        if (clave == null) {
            throw new IllegalArgumentException("Tipo de notificación no soportado: " + tipo);
        }

        return MessageFormat.format(messages.getString(clave), nombre);
    }
}

