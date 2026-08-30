package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

// Necesidad de situaciones puntuales o emergencias
@Entity
@Table(name = "necesidad_extraordinaria")
public class NecesidadExtraordinaria extends Necesidad {
    protected NecesidadExtraordinaria() {
    }
    public NecesidadExtraordinaria(SubCategoria subCategoria, String descripcion, Double cantRequerida) {
        super(subCategoria, descripcion, cantRequerida);
    }
}
