package ar.edu.utn.frba.domain.notificacion;

import ar.edu.utn.frba.domain.enumeracion.MEDIONOTIFICACION;
import lombok.Getter;

@Getter
public class Notificacion {

    private MEDIONOTIFICACION tipoMedio;
    private String message;
    private Destinatario destinatario;
    private Boolean leido;

    public Notificacion(MEDIONOTIFICACION tipoMedio, String message, Destinatario destinatario, Boolean leido) {
        this.tipoMedio = tipoMedio;
        this.message = message;
        this.destinatario = destinatario;
        this.leido = leido;
    }

    public void marcarComoLeido() {
        this.leido = true;
    }
}
