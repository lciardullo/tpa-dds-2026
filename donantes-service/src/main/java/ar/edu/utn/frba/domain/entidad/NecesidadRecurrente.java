package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
import lombok.Getter;
import lombok.Setter;

// Necesidad de consumo habitual
@Getter
@Setter
public class NecesidadRecurrente extends Necesidad {
    protected NecesidadRecurrente() {
    }

    public NecesidadRecurrente(SubCategoria subCategoria, String descripcion, Double cantRequerida, Frecuencia frecuencia) {
        super(TipoNecesidad.RECURRENTE, subCategoria, descripcion, cantRequerida, frecuencia);
    }

    public void reiniciarCiclo(){
        super.reiniciarCiclo();
    }
}
