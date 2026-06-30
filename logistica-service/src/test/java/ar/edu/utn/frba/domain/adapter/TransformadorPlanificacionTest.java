package ar.edu.utn.frba.domain.adapter;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransformadorPlanificacionTest {

    @Test
    void deberiaTransformarDatosRutasPlanificadasARutasPlanificadas() {
        TransformadorPlanificacion transformador = new TransformadorPlanificacion();
        Camion camion = new Camion("ABC123", 10, 3, 1000);
        camion.setId(7L);
        Entrega entrega1 = new Entrega(15L, "21", "44", null, 12.5d, 0d, EstadoEntrega.PENDIENTE, null, null, false);
        Entrega entrega2 = new Entrega(16L, "22", "45", null, 10d, 1d, EstadoEntrega.PENDIENTE, null, null, false);

        List<CamionEntregaPlanificada> asignaciones = List.of(
                new CamionEntregaPlanificada(camion, List.of(entrega1, entrega2))
        );

        List<RutaPlanificada> rutasPlanificadas = transformador.transformar(asignaciones);

        assertEquals(1, rutasPlanificadas.size());
        assertEquals(7L, rutasPlanificadas.getFirst().getCamion().getId());
        assertEquals("Ruta planificada camion 7", rutasPlanificadas.getFirst().getDescripcion());
        assertEquals(List.of(15L, 16L), rutasPlanificadas.getFirst().getEntregas().stream().map(entrega -> entrega.getId()).toList());
    }
}
