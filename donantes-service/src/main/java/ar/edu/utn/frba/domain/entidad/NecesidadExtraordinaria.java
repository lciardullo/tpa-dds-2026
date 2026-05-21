package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;

// Necesidad de situaciones puntuales o emergencias
public class NecesidadExtraordinaria extends Necesidad {
    public NecesidadExtraordinaria(SubCategoria subCategoria, String descripcion, Double cantRequerida) {
        super(subCategoria, descripcion, cantRequerida);
    }
}
