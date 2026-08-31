package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("HABIL_DONADOR")
public class MisionHabilDonador extends Mision {

    @Override
    public void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    ) {

        if (donacion.getCantidadBienes() >= this.objetivo) {
            progreso.completar();
        }
    }
}