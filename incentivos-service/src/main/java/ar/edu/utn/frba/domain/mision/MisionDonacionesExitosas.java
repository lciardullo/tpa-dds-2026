package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.enumeracion.EstadoDonacion;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DONACIONES_EXITOSAS")
public class MisionDonacionesExitosas extends Mision {

    @Override
    public void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    ) {

        if (donacion.getEstado() == EstadoDonacion.RECIBIDA_EXITOSAMENTE) {

            progreso.incrementar();

            if (fueCumplida(progreso)) {
                progreso.completar();
            }
        }
    }
}