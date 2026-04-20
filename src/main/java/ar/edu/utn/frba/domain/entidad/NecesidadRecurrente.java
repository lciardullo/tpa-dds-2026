package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;

// Necesidad de consumo habitual
public class NecesidadRecurrente extends Necesidad {
    private final Frecuencia frecuencia;

    public NecesidadRecurrente(SubCategoria subCategoria, String descripcion, Double cantRequerida, Frecuencia frecuencia) {
        super.setSubcategoria(subCategoria);
        super.setDescripcion(descripcion);
        super.setCantRequerida(cantRequerida);
        super.setCantRecibida(0.0);
        this.frecuencia = frecuencia;
    }

    public void reiniciarCiclo(){
        super.setCantRecibida(0.0);
    }
}

