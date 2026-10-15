package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.enumeracion.*;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.notificacion.NotiSender;
import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.repositories.notificacion.Interface.NotificacionRepository;
import ar.edu.utn.frba.service.notificacionService.*;
import ar.edu.utn.frba.service.notificacionService.imp.NotificacionServiceImp;
import org.junit.jupiter.api.*;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.*;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.support.TransactionTemplate;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
@Import({RecepcionNotificacionService.class, NotificacionServiceImp.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class NotificacionesConfiablesIntegrationTest {
    @Autowired RecepcionNotificacionService recepcion;
    @Autowired NotificacionRepository repository;
    @Autowired PlatformTransactionManager manager;
    @Autowired NotificacionServiceImp service;
    NotiSender sender;
    EnvioNotificacionesDispatcher dispatcher;
    @BeforeEach void iniciar() {
        repository.deleteAll();
        sender = mock(NotiSender.class);
        dispatcher = new EnvioNotificacionesDispatcher(repository, sender, manager);
    }
    NotificationCreateRequest request() {
        return new NotificationCreateRequest(UUID.randomUUID().toString(), "Prueba", new MedioContacto(TipoMedio.EMAIL,
                "prueba@example.invalid"), TipoNotificacion.DONANTE_ENTREGA_EXITOSA, "Entrega de prueba");
    }
    @Test void redeliveryCreaUnaSolaNotificacionYPendienteDeEnvio() {
        var request = request(); var id = UUID.randomUUID().toString();
        recepcion.recibir(id, request); recepcion.recibir(id, request); recepcion.recibir(id, request);
        assertEquals(1, repository.count());
        assertEquals("PENDIENTE", repository.findByEventoId(id).orElseThrow().getEstadoEnvio());
        verifyNoInteractions(sender);
    }
    @Test void falloDeProveedorQuedaPendienteYSeReintentaTrasReiniciar() {
        var id = UUID.randomUUID().toString(); recepcion.recibir(id, request());
        doThrow(new IllegalStateException("Proveedor caído")).doNothing().when(sender).enviarNotificacion(any());
        dispatcher.despachar();
        var n = repository.findByEventoId(id).orElseThrow();
        assertEquals("PENDIENTE", n.getEstadoEnvio()); assertEquals(1, n.getIntentosEnvio());
        assertTrue(n.getProximoIntento().isAfter(Instant.now()));
        dispatcher.despachar(); verify(sender, times(1)).enviarNotificacion(any());
        n.setProximoIntento(Instant.now().minusSeconds(1)); repository.saveAndFlush(n);
        new EnvioNotificacionesDispatcher(repository, sender, manager).despachar();
        var enviada = repository.findByEventoId(id).orElseThrow();
        assertEquals("ENVIADA", enviada.getEstadoEnvio()); assertNotNull(enviada.getEnviadaEn());
        assertEquals(2, enviada.getIntentosEnvio()); assertEquals(1, repository.count());
        dispatcher.despachar(); verify(sender, times(2)).enviarNotificacion(any());
    }
    @Test void rollbackNoConfirmaLaRecepcionNiDejaUnEnvioSuelto() {
        var tx = new TransactionTemplate(manager); var id = UUID.randomUUID().toString();
        assertThrows(IllegalStateException.class, () -> tx.execute(status -> {
            recepcion.recibir(id, request()); throw new IllegalStateException("Falla antes del commit");
        }));
        assertTrue(repository.findByEventoId(id).isEmpty());
        dispatcher.despachar(); verifyNoInteractions(sender);
    }

    @Test void marcarComoLeidaDuranteElEnvioNoResucitaElPendiente() throws Exception {
        var id = UUID.randomUUID().toString(); recepcion.recibir(id, request());
        var notificacionId = repository.findByEventoId(id).orElseThrow().getId();
        var enviando = new java.util.concurrent.CountDownLatch(1);
        var permitirEnvio = new java.util.concurrent.CountDownLatch(1);
        doAnswer(inv -> {
            enviando.countDown();
            assertTrue(permitirEnvio.await(5, java.util.concurrent.TimeUnit.SECONDS)); return null;
        }).when(sender).enviarNotificacion(any());
        var executor = java.util.concurrent.Executors.newFixedThreadPool(2);
        try {
            var envio = executor.submit(dispatcher::despachar);
            assertTrue(enviando.await(5, java.util.concurrent.TimeUnit.SECONDS));
            var leyendo = new java.util.concurrent.CountDownLatch(1);
            var lectura = executor.submit(() -> { leyendo.countDown(); return service.marcarComoLeida(notificacionId); });
            assertTrue(leyendo.await(5, java.util.concurrent.TimeUnit.SECONDS));
            Thread.sleep(150);
            assertFalse(lectura.isDone());
            permitirEnvio.countDown();
            envio.get(5, java.util.concurrent.TimeUnit.SECONDS); lectura.get(5, java.util.concurrent.TimeUnit.SECONDS);
            var enviada = repository.findByEventoId(id).orElseThrow();
            assertTrue(enviada.getLeida()); assertEquals("ENVIADA", enviada.getEstadoEnvio());
            dispatcher.despachar(); verify(sender, times(1)).enviarNotificacion(any());
        } finally { permitirEnvio.countDown(); executor.shutdownNow(); }
    }
}
