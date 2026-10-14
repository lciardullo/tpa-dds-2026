package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.Donacion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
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
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(asignada(99L)));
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

    @Test
    void descartaElResultadoAtrasadoSiElSegmentoYaNoEstaAsignado() {
        RutaPlanificada ruta = ruta(entrega(15L, 99L, EstadoEntrega.PENDIENTE));
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of());

        assertTrue(service().materializar(List.of(ruta)).isEmpty());

        verify(donacionesAdapter, never()).marcarListaParaEntregar(anyLong());
        verify(rutaRepository, never()).saveRuta(any());
        verifyNoInteractions(choferRepository);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoEntrega.class, names = {"EN_RUTA", "ENTREGADA", "FALLIDA", "REPLANIFICABLE", "NO_RECIBIDA"})
    void noMaterializaUnaEntregaQueYaAvanzoDeEstado(EstadoEntrega estado) {
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(asignada(99L)));

        assertTrue(service().materializar(List.of(ruta(entrega(15L, 99L, estado)))).isEmpty());

        verify(donacionesAdapter, never()).marcarListaParaEntregar(anyLong());
        verify(rutaRepository, never()).saveRuta(any());
    }

    @Test
    void conservaSoloLasEntregasQueSiguenDisponibles() {
        Entrega pendiente = entrega(16L, 100L, EstadoEntrega.PENDIENTE);
        RutaPlanificada ruta = ruta(entrega(15L, 99L, EstadoEntrega.PENDIENTE), pendiente);
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(asignada(100L)));
        prepararChofer();

        assertEquals(List.of(ruta), service().materializar(List.of(ruta)));

        assertEquals(List.of(pendiente), ruta.getEntregas());
        verify(donacionesAdapter, never()).marcarListaParaEntregar(99L);
        verify(donacionesAdapter).marcarListaParaEntregar(100L);
        verify(rutaRepository).saveRuta(ruta);
    }

    @ParameterizedTest
    @EnumSource(value = EstadoRuta.class, names = {"PENDIENTE", "EN_CURSO"})
    void excluyeUnSegmentoQueYaPerteneceAOtraRutaVigente(EstadoRuta estadoRuta) {
        RutaPlanificada existente = ruta(entrega(17L, 99L, EstadoEntrega.EN_RUTA));
        existente.setEstado(estadoRuta);
        when(rutaRepository.findAllRutas()).thenReturn(List.of(existente));
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(asignada(99L)));

        assertTrue(service().materializar(List.of(ruta(entrega(15L, 99L, EstadoEntrega.PENDIENTE)))).isEmpty());

        verify(rutaRepository, never()).saveRuta(any());
        verify(donacionesAdapter, never()).marcarListaParaEntregar(anyLong());
    }

    @Test
    void unaEntregaReplanificableEnOtraRutaNoBloqueaLaNuevaPlanificacion() {
        RutaPlanificada existente = ruta(entrega(17L, 99L, EstadoEntrega.REPLANIFICABLE));
        existente.setEstado(EstadoRuta.EN_CURSO);
        when(rutaRepository.findAllRutas()).thenReturn(List.of(existente));
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(asignada(99L)));
        prepararChofer();
        RutaPlanificada nueva = ruta(entrega(15L, 99L, EstadoEntrega.PENDIENTE));

        assertEquals(List.of(nueva), service().materializar(List.of(nueva)));
        verify(rutaRepository).saveRuta(nueva);
    }

    @Test
    void unaRutaFinalizadaNoReservaElSegmento() {
        RutaPlanificada existente = ruta(entrega(17L, 99L, EstadoEntrega.PENDIENTE));
        existente.setEstado(EstadoRuta.FINALIZADA);
        when(rutaRepository.findAllRutas()).thenReturn(List.of(existente));
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(asignada(99L)));
        prepararChofer();
        RutaPlanificada nueva = ruta(entrega(15L, 99L, EstadoEntrega.PENDIENTE));

        assertEquals(List.of(nueva), service().materializar(List.of(nueva)));
    }

    @Test
    void unaRutaDescartadaNoConsumeElChoferDeLaSiguiente() {
        RutaPlanificada vacia = ruta(entrega(15L, 99L, EstadoEntrega.PENDIENTE));
        RutaPlanificada valida = ruta(entrega(16L, 100L, EstadoEntrega.PENDIENTE));
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenReturn(List.of(asignada(100L)));
        prepararChofer();

        assertEquals(List.of(valida), service().materializar(List.of(vacia, valida)));
        verify(rutaRepository, never()).saveRuta(vacia);
        verify(rutaRepository).saveRuta(valida);
    }

    @Test
    void noModificaEstadosSiNoPuedeConsultarLaDisponibilidadActual() {
        when(donacionesAdapter.obtenerDonacionesAsignadas()).thenThrow(new IllegalStateException("Servicio caído"));

        assertThrows(IllegalStateException.class,
                () -> service().materializar(List.of(ruta(entrega(15L, 99L, EstadoEntrega.PENDIENTE)))));

        verify(donacionesAdapter, never()).marcarListaParaEntregar(anyLong());
        verify(rutaRepository, never()).saveRuta(any());
    }

    private MaterializacionRutasPlanificadasService service() {
        return new MaterializacionRutasPlanificadasService(rutaRepository, choferRepository, donacionesAdapter);
    }

    private Donacion asignada(Long segmentoId) {
        return new Donacion(22L, "Donación", null, null, null, 1d, 1d, segmentoId);
    }

    private Entrega entrega(Long id, Long segmentoId, EstadoEntrega estado) {
        return new Entrega(id, "10", "22", segmentoId.toString(), null, 1d, 1d, estado, null, null, false);
    }

    private RutaPlanificada ruta(Entrega... entregas) {
        return new RutaPlanificada(new Camion("AAA111", 10, 3, 1000), List.of(entregas));
    }

    private void prepararChofer() {
        Chofer chofer = new Chofer("Ana", "Perez", "12345678", "1122334455");
        chofer.setId(9L);
        when(choferRepository.findAll()).thenReturn(List.of(chofer));
    }
}
