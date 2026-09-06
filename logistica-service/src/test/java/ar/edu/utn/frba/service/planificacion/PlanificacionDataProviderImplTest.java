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
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class PlanificacionDataProviderImplTest {

    @Mock
    private CamionRepository camionRepository;

    @Mock
    private RutaRepository rutaRepository;

    @Mock
    private DonacionesAdapter donacionesAdapter;

    @Mock
    private EntregaRepository entregaRepository;

    @Test
    void deberiaReutilizarLaEntregaPersistidaPorIdDonacion() {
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
                new Donante(java.util.UUID.fromString("00000000-0000-0000-0000-000000000003"), "Donante", null),
                new EntidadBeneficiaria(9L, "Entidad", null, List.of(), null),
                new Direccion("Calle", "123", "Ciudad", "Provincia", 0d, 0d),
                10d,
                1d
        );
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(donacion));
        when(entregaRepository.findByIdDonacion("15"))
                .thenReturn(Optional.empty())
                .thenAnswer(invocation -> Optional.of(primeraEntrega));
        when(entregaRepository.save(any(Entrega.class))).thenAnswer(invocation -> {
            Entrega entrega = invocation.getArgument(0);
            entrega.setId(1L);
            primeraEntrega = entrega;
            return entrega;
        });

        List<Entrega> primera = provider.obtenerDonacionesAsignadasParaPlanificar();
        List<Entrega> segunda = provider.obtenerDonacionesAsignadasParaPlanificar();

        assertEquals(1, primera.size());
        assertEquals(1, segunda.size());
        assertSame(primera.getFirst(), segunda.getFirst());
        assertEquals("15", primera.getFirst().getIdDonacion());
        assertEquals(primera.getFirst().getId(), segunda.getFirst().getId());
    }

    private Entrega primeraEntrega;
}
