package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;

// Necesidad de situaciones puntuales o emergencias
public class NecesidadExtraordinaria extends Necesidad {
    protected NecesidadExtraordinaria() {
    }
    public NecesidadExtraordinaria(SubCategoria subCategoria, String descripcion, Double cantRequerida) {
        super(TipoNecesidad.EXTRAORDINARIA, subCategoria, descripcion, cantRequerida, null);
    }
}
