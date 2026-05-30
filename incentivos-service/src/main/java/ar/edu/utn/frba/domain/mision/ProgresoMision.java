package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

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
    private Set<String> categoriasDonadas = new HashSet<>();

    private Mision mision;

    public void incrementar() {
        incrementar(LocalDateTime.now());
    }

    public void incrementar(LocalDateTime fechaActualizacion) {
        this.valorActual++;
        this.ultimaActualizacion = fechaActualizacion;
    }

    public void completar() {
        completar(LocalDateTime.now());
    }

    public void completar(LocalDateTime fechaCompletada) {
        this.estado = EstadoProgresoMision.COMPLETADA;
        this.completadaEn = fechaCompletada;
    }

    public void resetear() {
        this.valorActual = 0;
    }

    public int calcularRestante() {
        return objetivo - valorActual;
    }
}
