package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ProgresoMision {

    private Long id;
    private int valorActual;
    private int objetivo;
    private EstadoProgresoMision estado;
    private LocalDateTime iniciadaEn;
    private LocalDateTime completadaEn;
    private LocalDateTime ultimaActualizacion;

    public void actualizarConDonacion(DonacionProcesada donacion) {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public void completar() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public void resetear() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public int calcularRestante() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }
}
