package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;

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