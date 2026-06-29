package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.client.donaciones.DonacionesClient;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaterializacionRutasPlanificadasServiceTest {

    @Mock
    private RutaRepository rutaRepository;

    @Mock
    private ChoferRepository choferRepository;

    @Mock
    private DonacionesClient donacionesClient;

    @Test
    void deberiaMaterializarYPersistirUnaRutaConEntregasCompletas() {
        MaterializacionRutasPlanificadasService service = new MaterializacionRutasPlanificadasService(
                rutaRepository,
                choferRepository,
                donacionesClient
        );

        RutaPlanificada rutaCruda = new RutaPlanificada();
        rutaCruda.setDescripcion("Ruta planificada route-001");
        rutaCruda.setCamionId(7L);
        rutaCruda.setEntregas(List.of(
                new Entrega(15L, null, null, null, 0d, 0d, EstadoEntrega.PENDIENTE, null, null, false)
        ));

        ResultadoPlanificacion resultadoPlanificacion = new ResultadoPlanificacion();
        resultadoPlanificacion.agregarRutaPlanificada(rutaCruda);

        Chofer choferDisponible = new Chofer("Ana", "Perez", "12345678", "1122334455");
        choferDisponible.setId(9L);

        when(choferRepository.findAll()).thenReturn(List.of(choferDisponible));
        when(rutaRepository.existsRutaActivaByChoferId(9L)).thenReturn(false);
        when(donacionesClient.obtenerDonacionesAsignadas()).thenReturn(List.of(
                new DonacionesClient.DonacionAsignadaResponse(
                        15L,
                        21L,
                        44L,
                        new DonacionesClient.BienDonadoAsignadoResponse(
                                "Arroz",
                                new BigDecimal("12.5"),
                                null,
                                null,
                                null,
                                "KG",
                                null
                        ),
                        new DireccionResponse("Av. Siempre Viva", "742", "Springfield", "Buenos Aires")
                )
        ));

        service.materializar(resultadoPlanificacion);

        ArgumentCaptor<RutaPlanificada> captor = ArgumentCaptor.forClass(RutaPlanificada.class);
        verify(rutaRepository).saveRuta(captor.capture());

        RutaPlanificada rutaPersistida = captor.getValue();
        assertEquals("Ruta planificada route-001", rutaPersistida.getDescripcion());
        assertEquals(7L, rutaPersistida.getCamionId());
        assertEquals(9L, rutaPersistida.getChoferId());
        assertEquals(1, rutaPersistida.getEntregas().size());

        Entrega entregaPersistida = rutaPersistida.getEntregas().getFirst();
        assertNotNull(entregaPersistida.getId());
        assertEquals("21", entregaPersistida.getIdEntidadBeneficiaria());
        assertEquals("44", entregaPersistida.getIdDonacion());
        assertEquals(12.5d, entregaPersistida.getPesoKg());
        assertEquals(0d, entregaPersistida.getVolumenM3());
        assertEquals("Av. Siempre Viva", entregaPersistida.getDireccion().getCalle());
        assertEquals("742", entregaPersistida.getDireccion().getNumero());
        assertEquals("Springfield", entregaPersistida.getDireccion().getCiudad());
        assertEquals("Buenos Aires", entregaPersistida.getDireccion().getProvincia());
    }
}
