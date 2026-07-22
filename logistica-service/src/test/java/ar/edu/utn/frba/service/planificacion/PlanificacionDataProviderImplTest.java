package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.Donacion;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.Donante;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.entrega.imp.EntregaRepositoryImp;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlanificacionDataProviderImplTest {

    @Mock
    private CamionRepository camionRepository;

    @Mock
    private RutaRepository rutaRepository;

    @Mock
    private DonacionesAdapter donacionesAdapter;

    @Test
    void deberiaReutilizarLaEntregaPersistidaPorIdDonacion() {
        EntregaRepository entregaRepository = new EntregaRepositoryImp();
        PlanificacionDataProviderImpl provider = new PlanificacionDataProviderImpl(
                camionRepository,
                rutaRepository,
                donacionesAdapter,
                new DonacionesAdapterMapper(),
                entregaRepository
        );

        Donacion donacion = new Donacion(
                15L,
                "Donacion test",
                new Donante(3L, "Donante", null),
                new EntidadBeneficiaria(9L, "Entidad", null, List.of(), null),
                new Direccion("Calle", "123", "Ciudad", "Provincia", 0d, 0d),
                10d,
                1d
        );
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(donacion));

        List<Entrega> primera = provider.obtenerDonacionesAsignadasParaPlanificar();
        List<Entrega> segunda = provider.obtenerDonacionesAsignadasParaPlanificar();

        assertEquals(1, entregaRepository.findAll().size());
        assertEquals(1, primera.size());
        assertEquals(1, segunda.size());
        assertSame(primera.getFirst(), segunda.getFirst());
        assertEquals("15", primera.getFirst().getIdDonacion());
        assertEquals(primera.getFirst().getId(), segunda.getFirst().getId());
    }
}
