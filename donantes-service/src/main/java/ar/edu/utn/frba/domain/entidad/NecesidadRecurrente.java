package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;

// Necesidad de consumo habitual
public class NecesidadRecurrente extends Necesidad {
    private final Frecuencia frecuencia;

    public NecesidadRecurrente(SubCategoria subCategoria, String descripcion, Double cantRequerida, Frecuencia frecuencia) {
        super(subCategoria, descripcion, cantRequerida);
        this.frecuencia = frecuencia;
    }

    public void reiniciarCiclo(){
        super.setCantRecibida(0.0);
    }
}

