package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ProgresoMision {

    private Long id;
    private int valorActual;
//        private int objetivo;
    private EstadoProgresoMision estado;

    private LocalDateTime iniciadaEn;
    private LocalDateTime completadaEn;
    private LocalDateTime ultimaActualizacion;

    private Mision mision;

    public void incrementar() {
        this.valorActual++;
        this.ultimaActualizacion = LocalDateTime.now();
    }

    public void completar() {
        this.estado = EstadoProgresoMision.COMPLETADA;
        this.completadaEn = LocalDateTime.now();
    }

    public void resetear() {
        this.valorActual = 0;
    }

//    public int calcularRestante() {
//        return objetivo - valorActual;
//    }
}