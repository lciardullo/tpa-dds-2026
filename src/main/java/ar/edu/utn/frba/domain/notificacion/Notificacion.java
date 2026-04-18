package ar.edu.utn.frba.domain.notificacion;

import ar.edu.utn.frba.domain.enumeracion.MedioNotificacion;

public class Notificacion {

    private MedioNotificacion tipoMedio;
    private String message;
    private Destinatario destinatario;
    private Boolean leido;

    public Notificacion(MedioNotificacion tipoMedio, String message, Destinatario destinatario, Boolean leido) {
        this.tipoMedio = tipoMedio;
        this.message = message;
        this.destinatario = destinatario;
        this.leido = leido;
    }

    public void marcarComoLeido() {
    }
}
