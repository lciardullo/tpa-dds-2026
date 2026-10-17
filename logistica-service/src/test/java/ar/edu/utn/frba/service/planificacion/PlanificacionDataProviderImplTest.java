package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.Donacion;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.Donante;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.domain.camion.Camion;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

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
    void deberiaReutilizarLaEntregaPersistidaPorIdDonacionSegmentada() {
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
                1d,
                99L
        );
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(donacion));
        when(entregaRepository.findByIdDonacionSegmentada("99"))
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
        assertEquals("99", primera.getFirst().getIdDonacionSegmentada());
        assertEquals(primera.getFirst().getId(), segunda.getFirst().getId());
    }

    @Test
    void deberiaRestablecerYDesvincularUnaEntregaReplanificable() {
        PlanificacionDataProviderImpl provider = new PlanificacionDataProviderImpl(
                camionRepository,
                rutaRepository,
                donacionesAdapter,
                new DonacionesAdapterMapper(),
                entregaRepository
        );
        Donacion donacion = new Donacion(
                15L,
                "Donacion replanificada",
                new Donante(java.util.UUID.fromString("00000000-0000-0000-0000-000000000003"), "Donante", null),
                new EntidadBeneficiaria(9L, "Entidad", null, List.of(), null),
                new Direccion("Calle", "123", "Ciudad", "Provincia", 0d, 0d),
                10d,
                1d,
                99L
        );
        Entrega entrega = new Entrega(1L, "9", "15", "99", donacion.direccionEntrega(), 10d, 1d,
                EstadoEntrega.REPLANIFICABLE, null, "No se pudo entregar", true);
        RutaPlanificada ruta = new RutaPlanificada(new Camion("AAA111", 10, 3, 1000), List.of(entrega));

        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(donacion));
        when(entregaRepository.findByIdDonacionSegmentada("99")).thenReturn(Optional.of(entrega));
        when(entregaRepository.save(any(Entrega.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(rutaRepository.findAllRutas()).thenReturn(List.of(ruta));

        Entrega resultado = provider.obtenerDonacionesAsignadasParaPlanificar().getFirst();

        assertEquals(EstadoEntrega.PENDIENTE, resultado.getEstado());
        assertEquals(false, resultado.isReplanificable());
        assertEquals(null, resultado.getMotivoFallida());
        assertEquals(null, resultado.getFechaEntrega());
        assertEquals(0, ruta.getEntregas().size());
        verify(rutaRepository).deleteRuta(ruta);
        verify(rutaRepository, never()).saveRuta(ruta);
    }

    private Entrega primeraEntrega;

    @Test void noReabreUnaRevisionAunqueDonacionesTodaviaDevuelvaAsignada() {
        var provider = new PlanificacionDataProviderImpl(camionRepository, rutaRepository, donacionesAdapter,
                new DonacionesAdapterMapper(), entregaRepository);
        var donacion = new Donacion(15L, "Prueba", new Donante(java.util.UUID.randomUUID(), "Donante", null),
                new EntidadBeneficiaria(9L, "Entidad", null, List.of(), null),
                new Direccion("Calle", "1", "Ciudad", "Provincia", 0d, 0d), 1d, 1d, 99L);
        var entrega = new Entrega(1L, "9", "15", "99", donacion.direccionEntrega(), 1d, 1d,
                EstadoEntrega.EN_REVISION, null, "No llegó", false);
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(donacion));
        when(entregaRepository.findByIdDonacionSegmentada("99")).thenReturn(Optional.of(entrega));
        assertEquals(List.of(), provider.obtenerDonacionesAsignadasParaPlanificar());
        assertEquals(EstadoEntrega.EN_REVISION, entrega.getEstado());
        verify(entregaRepository, never()).save(any());
    }
}
