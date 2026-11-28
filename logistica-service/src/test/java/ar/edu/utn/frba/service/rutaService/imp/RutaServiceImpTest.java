package ar.edu.utn.frba.service.rutaService.imp;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.dtos.ruta.ActualizarEntregaRequest;
import ar.edu.utn.frba.dtos.ruta.AccionEntrega;
import ar.edu.utn.frba.dtos.ruta.EntregaExitosaRequest;
import ar.edu.utn.frba.dtos.entrega.DonacionResponse;
import ar.edu.utn.frba.dtos.entrega.DonanteResponse;
import ar.edu.utn.frba.dtos.entrega.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.commonDto.TelefonoResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.env.MockEnvironment;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RutaServiceImpTest {

    @Mock private RutaRepository rutaRepository;
    @Mock private CamionRepository camionRepository;
    @Mock private ChoferRepository choferRepository;
    @Mock private EntregaRepository entregaRepository;
    @Mock private DonacionesAdapter donacionesAdapter;
    @Mock private DonacionesAdapterMapper donacionesAdapterMapper;

    @Test
    void deberiaRechazarFallarSinCampoReplanificable() {
        assertThrows(BusinessException.class, () -> service().actualizarEntrega(10L, 20L,
                new ActualizarEntregaRequest(AccionEntrega.FALLAR, null, "No se pudo entregar", null)));
    }

    @Test
    void alFallarUnaEntregaElAvisoIncluyeElMotivoSinElIndicadorDeReplanificacion() {
        var ruta = rutaEnCursoConEntrega(EstadoEntrega.EN_RUTA);
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));

        service().actualizarEntrega(10L, 20L,
                new ActualizarEntregaRequest(AccionEntrega.FALLAR, null, "Entidad cerrada", true));

        var entrega = ruta.getEntregas().getFirst();
        assertEquals(EstadoEntrega.REPLANIFICABLE, entrega.getEstado());
        var aviso = entrega.getEstadosPendientes().getLast();
        assertEquals("Entrega Fallida", aviso.getEstado());
        assertEquals("Motivo: Entidad cerrada.", aviso.getDetalleNotificacion());
    }

    @Test
    void alIniciarLaRutaElAvisoEnlazaAlPortalPublico() throws IOException {
        var entorno = new MockEnvironment();
        for (var fuente : new YamlPropertySourceLoader().load("logistica", new ClassPathResource("application.yaml"))) {
            entorno.getPropertySources().addLast(fuente);
        }
        String propiedad = "services.logistica.tracking-base-url";
        assertEquals("https://donatrackutng23.com/rutas", entorno.getRequiredProperty(propiedad));
        entorno.setProperty("DONATRACK_PUBLIC_URL", "https://portal.example");

        RutaPlanificada ruta = rutaPendienteConEntrega();
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        when(camionRepository.findById(1L)).thenReturn(Optional.of(ruta.getCamion()));
        when(choferRepository.findById(2L)).thenReturn(Optional.of(ruta.getChofer()));

        service(entorno.getRequiredProperty(propiedad)).iniciarRuta(10L);

        var aviso = ruta.getEntregas().getFirst().getEstadosPendientes().getLast();
        assertEquals("En Traslado", aviso.getEstado());
        assertEquals("Seguimiento en tiempo real: https://portal.example/rutas/10/seguimiento", aviso.getDetalleNotificacion());
    }

    @Test
    void noDeberiaIniciarUnaRutaSiElCamionYaTieneOtraEnCurso() {
        RutaPlanificada ruta = rutaPendienteConEntrega();
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        when(camionRepository.findById(1L)).thenReturn(Optional.of(ruta.getCamion()));
        when(rutaRepository.existsRutaActivaByCamionId(1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> service().iniciarRuta(10L));

        assertEquals(EstadoRuta.PENDIENTE, ruta.getEstado());
        verify(rutaRepository, never()).saveRuta(ruta);
    }

    @Test
    void noDeberiaIniciarUnaRutaSiElChoferYaTieneOtraEnCurso() {
        RutaPlanificada ruta = rutaPendienteConEntrega();
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        when(camionRepository.findById(1L)).thenReturn(Optional.of(ruta.getCamion()));
        when(choferRepository.findById(2L)).thenReturn(Optional.of(ruta.getChofer()));
        when(rutaRepository.existsRutaActivaByCamionId(1L)).thenReturn(false);
        when(rutaRepository.existsRutaActivaByChoferId(2L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> service().iniciarRuta(10L));

        assertEquals(EstadoRuta.PENDIENTE, ruta.getEstado());
        verify(rutaRepository, never()).saveRuta(ruta);
    }

    @Test
    void deberiaEliminarLaRutaVaciaLuegoDeReplanificar() {
        RutaPlanificada ruta = rutaEnCursoConEntrega(EstadoEntrega.REPLANIFICABLE);
        Entrega entrega = ruta.getEntregas().getFirst();
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));

        service().volverEntregaAPendiente(10L, 20L);

        assertEquals("Asignada", entrega.getEstadosPendientes().getFirst().getEstado());
        verify(entregaRepository).save(entrega);
        verify(rutaRepository).deleteRuta(ruta);
        verify(rutaRepository, never()).saveRuta(ruta);
        assertEquals(0, ruta.getEntregas().size());
        assertEquals(EstadoEntrega.PENDIENTE, entrega.getEstado());
        assertEquals(EstadoRuta.EN_CURSO, ruta.getEstado());
    }

    @Test
    void noDeberiaDesvincularLaEntregaSiFallaLaReplanificacion() {
        RutaPlanificada ruta = rutaEnCursoConEntrega(EstadoEntrega.REPLANIFICABLE);
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        doThrow(new BusinessException("No se pudo replanificar la donacion"))
                .when(entregaRepository).save(any(Entrega.class));

        assertThrows(BusinessException.class, () -> service().volverEntregaAPendiente(10L, 20L));

        assertEquals(1, ruta.getEntregas().size());
        verify(rutaRepository, never()).saveRuta(ruta);
    }

    @Test
    void noDeberiaFinalizarUnaRutaConEntregasActivas() {
        RutaPlanificada ruta = rutaEnCursoConEntrega(EstadoEntrega.PENDIENTE);
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));

        assertThrows(BusinessException.class, () -> service().finalizarRuta(10L));

        verify(rutaRepository, never()).saveRuta(ruta);
    }

    @Test
    void deberiaMarcarLaDonacionSegmentadaComoEntregadaAlConfirmarLaEntrega() {
        RutaPlanificada ruta = rutaEnCursoConEntrega(EstadoEntrega.EN_RUTA);
        Entrega entrega = ruta.getEntregas().getFirst();
        entrega.setIdDonacionSegmentada("301");
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        when(rutaRepository.saveRuta(ruta)).thenReturn(ruta);
        when(donacionesAdapter.obtenerEntidadBeneficiaria(1L)).thenReturn(null);
        when(donacionesAdapter.obtenerDonacion(30L)).thenReturn(null);
        when(donacionesAdapterMapper.toEntidadBeneficiariaResponse(null)).thenReturn(
                new EntidadBeneficiariaResponse(1L, "Entidad", new TelefonoResponse("111111"), List.of(), null));
        when(donacionesAdapterMapper.toDonacionResponse(null)).thenReturn(
                new DonacionResponse(30L, "Donacion", new DonanteResponse(
                        UUID.randomUUID(), "Donante", new ar.edu.utn.frba.client.notificacion.medioContacto.MedioContacto(
                                ar.edu.utn.frba.client.notificacion.medioContacto.TipoMedio.EMAIL, "donante@example.com"))));

        var respuesta = service().confirmarEntregaExitosa(10L, 20L, new EntregaExitosaRequest("https://comprobantes/20"));

        assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstado());
        assertEquals(301L, respuesta.entregas().getFirst().idDonacionSegmentada());
        assertEquals(30L, respuesta.entregas().getFirst().donacion().id());
        assertEquals("Entregada", entrega.getEstadosPendientes().getFirst().getEstado());
        verify(rutaRepository).saveRuta(ruta);
    }

    private RutaPlanificada rutaEnCursoConEntrega(EstadoEntrega estadoEntrega) {
        Camion camion = new Camion("AAA111", 10, 3, 1000);
        camion.setId(1L);
        Chofer chofer = new Chofer("Luis", "Gomez", "30123456", "+541112223333");
        chofer.setId(2L);
        Entrega entrega = new Entrega(
                20L,
                "1",
                "30",
                "30",
                new Direccion("San Martin", "456", "La Plata", "Buenos Aires", 0d, 0d),
                10d,
                1d,
                estadoEntrega,
                null,
                null,
                estadoEntrega == EstadoEntrega.REPLANIFICABLE
        );
        RutaPlanificada ruta = new RutaPlanificada(camion, List.of(entrega));
        ruta.setId(10L);
        ruta.setChofer(chofer);
        ruta.setEstado(EstadoRuta.EN_CURSO);
        return ruta;
    }

    @Test
    void entidadConfirmaDespuesDelChoferYDeFinalizarLaRutaSinDuplicarElEvento() {
        var ruta = rutaEnCursoConEntrega(EstadoEntrega.ENTREGADA);
        ruta.setEstado(EstadoRuta.FINALIZADA);
        var entrega = ruta.getEntregas().getFirst();
        var fecha = java.time.LocalDateTime.of(2026, 10, 16, 10, 0);
        entrega.setFechaEntrega(fecha);
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        var request = new ActualizarEntregaRequest(AccionEntrega.CONFIRMAR_RECEPCION, null, null, null);
        var respuesta = service().actualizarEntrega(10L, 20L, request);
        org.junit.jupiter.api.Assertions.assertTrue(respuesta.entregas().getFirst().recepcionConfirmada());
        assertEquals(fecha, entrega.getFechaEntrega());
        org.junit.jupiter.api.Assertions.assertTrue(entrega.getEstadosPendientes().isEmpty());
        service().actualizarEntrega(10L, 20L, request);
        verify(rutaRepository).saveRuta(ruta);
    }

    @Test
    void entidadPuedeConfirmarAntesDelChoferPeroNoUnaEntregaPendienteOFallida() {
        var ruta = rutaEnCursoConEntrega(EstadoEntrega.EN_RUTA);
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        service().actualizarEntrega(10L, 20L, new ActualizarEntregaRequest(AccionEntrega.CONFIRMAR_RECEPCION, null, null, null));
        var entrega = ruta.getEntregas().getFirst();
        org.junit.jupiter.api.Assertions.assertTrue(entrega.isRecepcionConfirmada());
        assertEquals(EstadoEntrega.ENTREGADA, entrega.getEstado());
        assertEquals(1, entrega.getEstadosPendientes().size());
        for (var estado : List.of(EstadoEntrega.PENDIENTE, EstadoEntrega.FALLIDA, EstadoEntrega.NO_RECIBIDA)) {
            var otra = rutaEnCursoConEntrega(estado);
            when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(otra));
            assertThrows(BusinessException.class, () -> service().actualizarEntrega(10L, 20L,
                    new ActualizarEntregaRequest(AccionEntrega.CONFIRMAR_RECEPCION, null, null, null)));
        }
    }

    private RutaPlanificada rutaPendienteConEntrega() {
        RutaPlanificada ruta = rutaEnCursoConEntrega(EstadoEntrega.PENDIENTE);
        ruta.setEstado(EstadoRuta.PENDIENTE);
        return ruta;
    }

    @Test void reclamoTrasFinalizarRutaQuedaEnRevisionYNoSeSobrescribe() {
        var ruta = rutaEnCursoConEntrega(EstadoEntrega.ENTREGADA);
        ruta.setEstado(EstadoRuta.FINALIZADA);
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        when(rutaRepository.saveRuta(ruta)).thenReturn(ruta);
        service().actualizarEntrega(10L, 20L, new ActualizarEntregaRequest(AccionEntrega.NO_RECIBIDA, null, "No llegó", null));
        assertEquals(EstadoEntrega.EN_REVISION, ruta.getEntregas().getFirst().getEstado());
        ruta.setEstado(EstadoRuta.EN_CURSO);
        assertThrows(BusinessException.class, () -> service().confirmarEntregaExitosa(10L, 20L, null));
        service().actualizarEntrega(10L, 20L, new ActualizarEntregaRequest(AccionEntrega.RESOLVER_ASIGNADA, null, "Volver a enviar", null));
        assertEquals(EstadoEntrega.REPLANIFICABLE, ruta.getEntregas().getFirst().getEstado());
        assertEquals("Asignada", ruta.getEntregas().getFirst().getEstadosPendientes().getLast().getEstado());
    }

    private RutaServiceImp service() {
        return service("http://localhost:8082/api/v1/rutas");
    }

    private RutaServiceImp service(String trackingBaseUrl) {
        return new RutaServiceImp(
                rutaRepository,
                camionRepository,
                choferRepository,
                entregaRepository,
                donacionesAdapter,
                donacionesAdapterMapper,
                trackingBaseUrl
        );
    }

    @Test
    void cambiarChoferNoRecreaEntregasNiModificaSusIds() {
        var ruta = rutaPendienteConEntrega();
        var originales = List.copyOf(ruta.getEntregas());
        var nuevo = new Chofer("Ana", "Perez", "30111222", "1122334455"); nuevo.setId(8L);
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        when(choferRepository.findById(8L)).thenReturn(Optional.of(nuevo));
        when(rutaRepository.findAllRutas()).thenReturn(List.of(ruta));
        when(rutaRepository.saveRuta(ruta)).thenReturn(ruta);
        service().asignarChofer(10L, 8L);
        assertEquals(nuevo, ruta.getChofer());
        org.junit.jupiter.api.Assertions.assertSame(originales.getFirst(), ruta.getEntregas().getFirst());
        assertEquals(20L, ruta.getEntregas().getFirst().getId());
    }

    @Test
    void noCambiaChoferDeUnaRutaEnCurso() {
        var ruta = rutaEnCursoConEntrega(EstadoEntrega.EN_RUTA);
        when(rutaRepository.findRutaById(10L)).thenReturn(Optional.of(ruta));
        assertThrows(BusinessException.class, () -> service().asignarChofer(10L, 8L));
        verify(rutaRepository, never()).saveRuta(any());
    }
}
