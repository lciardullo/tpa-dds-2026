package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaterializacionRutasPlanificadasServiceTest {

    @Mock
    private RutaRepository rutaRepository;

    @Mock
    private ChoferRepository choferRepository;

    @Mock
    private DonacionesAdapter donacionesAdapter;

    @Test
    void deberiaMaterializarYPersistirUnaRutaConEntregasCompletas() {
        MaterializacionRutasPlanificadasService service = new MaterializacionRutasPlanificadasService(
                rutaRepository,
                choferRepository,
                donacionesAdapter
        );

        Camion camion = new Camion("AAA111", 10, 3, 1000);
        camion.setId(7L);
        RutaPlanificada rutaCruda = new RutaPlanificada(camion, List.of(
                new Entrega(15L, "10", "22", "99", null, 0d, 0d, EstadoEntrega.PENDIENTE, null, null, false)
        ));
        rutaCruda.setDescripcion("Ruta planificada route-001");

        Chofer choferDisponible = new Chofer("Ana", "Perez", "12345678", "1122334455");
        choferDisponible.setId(9L);

        when(choferRepository.findAll()).thenReturn(List.of(choferDisponible));
        when(rutaRepository.existsRutaActivaByChoferId(9L)).thenReturn(false);
        service.materializar(List.of(rutaCruda));

        ArgumentCaptor<RutaPlanificada> captor = ArgumentCaptor.forClass(RutaPlanificada.class);
        verify(rutaRepository).saveRuta(captor.capture());

        RutaPlanificada rutaPersistida = captor.getValue();
        assertSame(rutaCruda, rutaPersistida);
        assertEquals("Ruta planificada route-001", rutaPersistida.getDescripcion());
        assertEquals(7L, rutaPersistida.getCamion().getId());
        assertEquals(9L, rutaPersistida.getChofer().getId());
        assertEquals(1, rutaPersistida.getEntregas().size());

        Entrega entregaPersistida = rutaPersistida.getEntregas().getFirst();
        assertNotNull(entregaPersistida.getId());
        assertEquals(rutaCruda.getEntregas().getFirst().getId(), entregaPersistida.getId());
        assertEquals(rutaCruda.getEntregas().getFirst().getIdEntidadBeneficiaria(), entregaPersistida.getIdEntidadBeneficiaria());
        assertEquals(rutaCruda.getEntregas().getFirst().getIdDonacion(), entregaPersistida.getIdDonacion());
        assertEquals(rutaCruda.getEntregas().getFirst().getIdDonacionSegmentada(), entregaPersistida.getIdDonacionSegmentada());
        assertEquals(rutaCruda.getEntregas().getFirst().getPesoKg(), entregaPersistida.getPesoKg());
        assertEquals(0d, entregaPersistida.getVolumenM3());
        assertEquals(rutaCruda.getEntregas().getFirst().getDireccion(), entregaPersistida.getDireccion());
        verify(donacionesAdapter).marcarListaParaEntregar(99L);
    }
}
