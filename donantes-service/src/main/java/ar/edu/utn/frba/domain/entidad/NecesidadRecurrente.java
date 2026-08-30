package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// Necesidad de consumo habitual
@Getter
@Setter
@Entity
@Table(name = "necesidad_recurrente")
public class NecesidadRecurrente extends Necesidad {
    @Enumerated(EnumType.STRING)
    private Frecuencia frecuencia;

    protected NecesidadRecurrente() {
    }

    public NecesidadRecurrente(SubCategoria subCategoria, String descripcion, Double cantRequerida, Frecuencia frecuencia) {
        super(subCategoria, descripcion, cantRequerida);
        this.frecuencia = frecuencia;
    }

    public void reiniciarCiclo(){
        super.setCantRecibida(0.0);
    }
}
