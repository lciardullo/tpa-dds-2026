package ar.edu.utn.frba;

import ar.edu.utn.frba.repositories.notificacion.Interface.NotificacionRepository;
import ar.edu.utn.frba.service.notificacionService.RecepcionNotificacionService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.*;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@EnabledIfEnvironmentVariable(named = "TEST_RABBIT_PORT", matches = ".+")
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:notificaciones-rabbit;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop",
    "donnatrack.envios.enabled=false", "jwt.secret=clave-de-prueba-segura-de-mas-de-treinta-y-dos-caracteres"
})
class NotificacionesRabbitIntegrationTest {
    @Autowired RabbitTemplate rabbit;
    @Autowired NotificacionRepository repository;
    @MockitoSpyBean RecepcionNotificacionService recepcion;
    @DynamicPropertySource static void rabbit(DynamicPropertyRegistry r) {
        r.add("spring.rabbitmq.port", () -> System.getenv("TEST_RABBIT_PORT"));
    }
    Message mensaje(String id, String texto) {
        var props = new MessageProperties(); props.setMessageId(id);
        props.setContentType(MessageProperties.CONTENT_TYPE_JSON); props.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
        return new Message(texto.getBytes(StandardCharsets.UTF_8), props);
    }
    String payload() {
        return "{\"idExterno\":\"" + UUID.randomUUID() + "\",\"nombre\":\"Prueba\","
                + "\"medioContacto\":{\"id\":123,\"preferido\":true,\"tipo\":\"EMAIL\",\"valor\":\"prueba@example.invalid\"},"
                + "\"tipo\":\"DONANTE_ENTREGA_EXITOSA\",\"detalle\":\"Prueba de entrega\"}";
    }
    void esperar(String id) throws Exception {
        long limite = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(20);
        while (System.nanoTime() < limite) {
            if (repository.findByEventoId(id).isPresent()) return;
            Thread.sleep(100);
        }
        fail("No se recibió el aviso " + id);
    }
    @Test void mensajesDuplicadosNoDuplicanLaNotificacion() throws Exception {
        String id = UUID.randomUUID().toString(); var mensaje = mensaje(id, payload());
        rabbit.send("eventos", "notificacion.logistica", mensaje);
        rabbit.send("eventos", "notificacion.logistica", mensaje);
        esperar(id);
        assertEquals("PENDIENTE", repository.findByEventoId(id).orElseThrow().getEstadoEnvio());
        verify(recepcion, timeout(5000).times(2)).recibir(eq(id), any());
        assertEquals(1, repository.findAll().stream().filter(n -> id.equals(n.getEventoId())).count());
    }
    @Test void falloDeBaseSeReintentaPorLaColaConDemora() throws Exception {
        String id = UUID.randomUUID().toString();
        doThrow(new IllegalStateException("Base temporalmente caída")).doCallRealMethod().when(recepcion).recibir(eq(id), any());
        rabbit.send("eventos", "notificacion.logistica", mensaje(id, payload()));
        esperar(id);
        verify(recepcion, times(2)).recibir(eq(id), any());
        assertEquals("PENDIENTE", repository.findByEventoId(id).orElseThrow().getEstadoEnvio());
    }
    @Test void mensajeInvalidoQuedaConservadoEnLaColaDeErrores() {
        String id = UUID.randomUUID().toString();
        rabbit.send("eventos", "notificacion.logistica", mensaje(id, "no-es-json"));
        Message error = rabbit.receive("q.notificaciones.errores", 10000);
        assertNotNull(error); assertEquals(id, error.getMessageProperties().getMessageId());
        assertEquals("no-es-json", new String(error.getBody(), StandardCharsets.UTF_8));
    }
}
