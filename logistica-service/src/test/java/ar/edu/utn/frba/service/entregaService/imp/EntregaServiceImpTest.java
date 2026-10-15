package ar.edu.utn.frba.service.entregaService.imp;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.*;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EntregaServiceImpTest {
    @Test void exponeElIdDelSegmentoIndependienteDeLaDonacionOriginal() {
        var repositorio = mock(EntregaRepository.class);
        var donaciones = mock(DonacionesAdapter.class);
        var servicio = new EntregaServiceImp(repositorio, donaciones, new DonacionesAdapterMapper());
        var direccion = new Direccion("Calle", "1", "Ciudad", "Provincia", 0d, 0d);
        var entrega = new Entrega(10L, "7", "50", "101", direccion, 1d, 1d, EstadoEntrega.EN_RUTA, null, null, false);
        var antigua = new Entrega(11L, "7", "50", direccion, 1d, 1d, EstadoEntrega.PENDIENTE, null, null, false);
        when(repositorio.findAll()).thenReturn(List.of(entrega, antigua));
        when(donaciones.obtenerEntidadBeneficiaria(7L)).thenReturn(new EntidadBeneficiaria(7L, "Entidad", null, List.of(), direccion));
        when(donaciones.obtenerDonacion(50L)).thenReturn(new Donacion(50L, "Original",
                new Donante(java.util.UUID.randomUUID(), "Donante", null)));

        var respuestas = servicio.findAll();

        assertEquals(50L, respuestas.get(0).donacion().id());
        assertEquals(101L, respuestas.get(0).idDonacionSegmentada());
        assertNull(respuestas.get(1).idDonacionSegmentada());
    }
}
