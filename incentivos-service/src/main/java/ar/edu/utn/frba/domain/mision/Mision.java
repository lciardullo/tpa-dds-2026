package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.insignia.Insignia;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class Mision {

    protected Long id;
    protected String nombre;
    protected String descripcion;
    protected CategoriaDonante categoria;
    protected int orden;
    protected int objetivo;
    protected Boolean activa;
    private Insignia insignia;

    public abstract void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    );

    public boolean fueCumplida(ProgresoMision progreso) {
        return progreso.getValorActual() >= objetivo;
    }
}
