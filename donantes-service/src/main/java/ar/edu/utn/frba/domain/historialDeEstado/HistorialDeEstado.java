package ar.edu.utn.frba.domain.historialDeEstado;

import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;
import lombok.Getter;

import java.time.LocalDateTime;

public class HistorialDeEstado {
    private LocalDateTime fechaHora;
    @Getter
    private EstadoDonacion estadoDonacion;
    private String justificacion;

    public HistorialDeEstado(EstadoDonacion estadoDonacion, String justificacion) {
        this.fechaHora = LocalDateTime.now();
        this.estadoDonacion = estadoDonacion;
        this.justificacion = justificacion;
    }

    public HistorialDeEstado(EstadoDonacion estadoDonacion) {
        this.fechaHora = LocalDateTime.now();
        this.estadoDonacion = estadoDonacion;
        this.justificacion = null;
    }



}

