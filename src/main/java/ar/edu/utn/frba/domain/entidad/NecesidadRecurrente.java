package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;

import java.time.LocalDate;

// Necesidad de consumo habitual
public class NecesidadRecurrente extends Necesidad {
    private Frecuencia frecuencia;

    public NecesidadRecurrente(SubCategoria subCategoria, String descripcion, Integer cantRequerida, Frecuencia frecuencia) {
        super.setSubcategoria(subCategoria);
        super.setDescripcion(descripcion);
        super.setCantRequerida(cantRequerida);
        super.setCantRecibida(0);
        this.frecuencia = frecuencia;
    }

    public void reiniciarCiclo(){
        super.setCantRecibida(0);
    }
}

