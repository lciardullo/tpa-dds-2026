package ar.edu.utn.frba.service.rutaService.imp;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.dtos.ruta.ActualizarEntregaRequest;
import ar.edu.utn.frba.dtos.ruta.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.dtos.ruta.AccionEntrega;
import ar.edu.utn.frba.dtos.ruta.AccionRuta;
import ar.edu.utn.frba.dtos.ruta.EntregaExitosaRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import ar.edu.utn.frba.event.NotificacionLogisticaPublisher;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RutaServiceImpTest {

    @Mock private RutaRepository rutaRepository;
    @Mock private CamionRepository camionRepository;
    @Mock private ChoferRepository choferRepository;
    @Mock private NotificacionLogisticaPublisher notificacionLogisticaPublisher;
    @Mock private DonacionesAdapter donacionesAdapter;
    @Mock private DonacionesAdapterMapper donacionesAdapterMapper;

    @Test
    void deberiaDelegarLaAccionConfirmarAlMetodoExistente() {
        RutaServiceImp service = spy(service());
        doReturn(null).when(service).confirmarEntregaExitosa(eq(10L), eq(20L), any(EntregaExitosaRequest.class));

        service.actualizarEntrega(10L, 20L,
                new ActualizarEntregaRequest(AccionEntrega.CONFIRMAR, "https://comprobantes/20", null, null));

        ArgumentCaptor<EntregaExitosaRequest> requestCaptor = ArgumentCaptor.forClass(EntregaExitosaRequest.class);
        verify(service).confirmarEntregaExitosa(eq(10L), eq(20L), requestCaptor.capture());
        org.junit.jupiter.api.Assertions.assertEquals("https://comprobantes/20", requestCaptor.getValue().comprobanteUrl());
    }

    @Test
    void deberiaRechazarFallarSinCampoReplanificable() {
        assertThrows(BusinessException.class, () -> service().actualizarEntrega(10L, 20L,
                new ActualizarEntregaRequest(AccionEntrega.FALLAR, null, "No se pudo entregar", null)));
    }

    @Test
    void deberiaDelegarLaAccionIniciarAlMetodoExistente() {
        RutaServiceImp service = spy(service());
        doReturn(null).when(service).iniciarRuta(10L);

        service.actualizarEstadoRuta(10L, new ActualizarEstadoRutaRequest(AccionRuta.INICIAR));

        verify(service).iniciarRuta(10L);
    }

    private RutaServiceImp service() {
        return new RutaServiceImp(
                rutaRepository,
                camionRepository,
                choferRepository,
                notificacionLogisticaPublisher,
                donacionesAdapter,
                donacionesAdapterMapper,
                "http://localhost:8082/api/v1/rutas"
        );
    }
}
