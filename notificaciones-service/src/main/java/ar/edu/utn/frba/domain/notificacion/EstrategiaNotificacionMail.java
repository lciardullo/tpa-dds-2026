package ar.edu.utn.frba.domain.notificacion;

public class EstrategiaNotificacionMail implements IEstrategiaNotificacion {

    @Override
    public void enviarNotificacion(Notificacion notificacion) {
        String mail = notificacion.getMedio().getValor();
        String mensaje = notificacion.getMensaje();
    }
}
