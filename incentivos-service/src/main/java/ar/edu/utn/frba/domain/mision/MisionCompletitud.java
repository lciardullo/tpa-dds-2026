package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;

import java.util.HashSet;
import java.util.Set;

public class MisionCompletitud extends Mision {

    private final Set<String> categoriasDonadas = new HashSet<>();

    @Override
    public void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    ) {

        categoriasDonadas.add(
                donacion.getCategoriaDonacion()
        );

        progreso.setValorActual(
                categoriasDonadas.size()
        );

        if (fueCumplida(progreso)) {
            progreso.completar();
        }
    }
}