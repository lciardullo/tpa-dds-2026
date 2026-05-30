package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;
public class MisionCompletitud extends Mision {

    @Override
    public void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    ) {

        progreso.getCategoriasDonadas().add(
                donacion.getCategoriaDonacion()
        );

        progreso.setValorActual(
                progreso.getCategoriasDonadas().size()
        );

        if (fueCumplida(progreso)) {
            progreso.completar();
        }
    }
}
