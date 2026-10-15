package ar.edu.utn.frba.event;

import ar.edu.utn.frba.config.RabbitMQConfig;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "TEST_RABBIT_PORT", matches = ".+")
class EstadoDonacionPublisherIntegrationTest {
    CachingConnectionFactory connection;
    RabbitAdmin admin;
    RabbitTemplate rabbit;
    String exchange;

    @BeforeEach void iniciar() {
        connection = new CachingConnectionFactory("127.0.0.1", Integer.parseInt(System.getenv("TEST_RABBIT_PORT")));
        connection.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        connection.setPublisherReturns(true);
        admin = new RabbitAdmin(connection);
        exchange = "test.estados." + UUID.randomUUID();
        admin.declareExchange(new DirectExchange(exchange));
        var config = new RabbitMQConfig();
        rabbit = config.rabbitTemplate(connection, config.jsonMessageConverter());
    }

    @AfterEach void cerrar() { admin.deleteExchange(exchange); connection.destroy(); }

    @Test void noConfirmaUnEventoSinColaDeDestino() {
        assertThrows(IllegalStateException.class, () -> new EstadoDonacionPublisher(rabbit, exchange).publicar(evento()));
    }

    @Test void confirmaMensajePersistenteConElContratoDelConsumidor() {
        var cola = admin.declareQueue();
        assertNotNull(cola);
        admin.declareBinding(BindingBuilder.bind(cola).to(new DirectExchange(exchange)).with("logistica.estado"));
        var evento = evento();
        new EstadoDonacionPublisher(rabbit, exchange).publicar(evento);
        var recibido = rabbit.receive(cola.getName(), 5000);
        assertNotNull(recibido);
        assertEquals(evento.eventoId(), recibido.getMessageProperties().getMessageId());
        assertEquals(MessageDeliveryMode.PERSISTENT, recibido.getMessageProperties().getReceivedDeliveryMode());
        assertEquals(evento, rabbit.getMessageConverter().fromMessage(recibido));
        admin.deleteQueue(cola.getName());
    }

    private EstadoDonacionEvent evento() {
        return new EstadoDonacionEvent(UUID.randomUUID().toString(), 101L, 1, "En Traslado", Instant.now());
    }
}
