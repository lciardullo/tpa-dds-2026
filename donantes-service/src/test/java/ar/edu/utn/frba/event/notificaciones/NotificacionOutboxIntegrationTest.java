package ar.edu.utn.frba.event.notificaciones;

import org.junit.jupiter.api.*;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.*;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import java.time.Instant;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
@Import({NotificacionOutbox.class, NotificacionOutboxIntegrationTest.JsonConfig.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class NotificacionOutboxIntegrationTest {
    @org.springframework.boot.test.context.TestConfiguration static class JsonConfig {
        @Bean ObjectMapper objectMapper() { return JsonMapper.builder().findAndAddModules().build(); }
    }
    @Autowired NotificacionOutbox outbox;
    @Autowired NotificacionOutboxRepository repository;
    @Autowired PlatformTransactionManager manager;
    RabbitTemplate rabbit;
    NotificacionOutboxDispatcher dispatcher;
    @BeforeEach void iniciar() {
        repository.deleteAll(); rabbit = mock(RabbitTemplate.class);
        dispatcher = new NotificacionOutboxDispatcher(repository, rabbit, manager, "eventos");
    }
    void guardar() {
        new TransactionTemplate(manager).executeWithoutResult(s -> outbox.guardar("notificacion.logistica", Map.of("nombre", "Prueba")));
    }
    @Test void rollbackDelNegocioNoDejaUnAvisoPublicado() {
        assertThrows(IllegalStateException.class, () -> new TransactionTemplate(manager).execute(s -> {
            outbox.guardar("notificacion.logistica", Map.of("nombre", "Prueba")); throw new IllegalStateException("Rollback");
        }));
        assertEquals(0, repository.count()); dispatcher.despachar(); verifyNoInteractions(rabbit);
    }
    @Test void caidaDeRabbitConservaElAvisoYReinicioPublicaConElMismoId() {
        guardar(); var id = repository.findAll().getFirst().getId();
        doThrow(new IllegalStateException("Rabbit caído")).when(rabbit).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
        dispatcher.despachar();
        var pendiente = repository.findById(id).orElseThrow();
        assertFalse(pendiente.isEnviado()); assertEquals(1, pendiente.getIntentos());
        assertTrue(pendiente.getProximoIntento().isAfter(Instant.now()));
        dispatcher.despachar(); verify(rabbit, times(1)).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
        pendiente.setProximoIntento(Instant.now().minusSeconds(1)); repository.saveAndFlush(pendiente);
        doAnswer(inv -> {
            Message mensaje = inv.getArgument(2); CorrelationData confirmacion = inv.getArgument(3);
            assertEquals(id, mensaje.getMessageProperties().getMessageId());
            confirmacion.getFuture().complete(new CorrelationData.Confirm(true, null)); return null;
        }).when(rabbit).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
        new NotificacionOutboxDispatcher(repository, rabbit, manager, "eventos").despachar();
        assertTrue(repository.findById(id).orElseThrow().isEnviado());
        dispatcher.despachar(); verify(rabbit, times(2)).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
    }
    @Test void nackNoMarcaComoEnviado() {
        guardar();
        doAnswer(inv -> {
            CorrelationData confirmacion = inv.getArgument(3);
            confirmacion.getFuture().complete(new CorrelationData.Confirm(false, "No persistido")); return null;
        }).when(rabbit).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));
        dispatcher.despachar();
        assertFalse(repository.findAll().getFirst().isEnviado());
    }
}
