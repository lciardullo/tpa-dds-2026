package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import lombok.Getter;

@Getter
public abstract class Mision {

    protected Long id;
    protected String nombre;
    protected String descripcion;
    protected CategoriaDonante categoria;
    protected int orden;
    protected int objetivo;
    protected Boolean activa;

    public abstract void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    );

    public boolean fueCumplida(ProgresoMision progreso) {
        return progreso.getValorActual() >= objetivo;
    }
}