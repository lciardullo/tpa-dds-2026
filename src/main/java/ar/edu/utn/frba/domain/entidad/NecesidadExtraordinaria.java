package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;

// Necesidad de situaciones puntuales o emergencias
public class NecesidadExtraordinaria extends Necesidad {
    public NecesidadExtraordinaria(SubCategoria subCategoria, String descripcion, Integer cantRequerida) {
        super.setSubcategoria(subCategoria);
        super.setDescripcion(descripcion);
        super.setCantRequerida(cantRequerida);
        super.setCantRecibida(0);
    }
}
