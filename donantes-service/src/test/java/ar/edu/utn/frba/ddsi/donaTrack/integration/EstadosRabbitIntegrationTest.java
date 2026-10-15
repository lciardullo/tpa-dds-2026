package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.config.EstadosLogisticaRabbitConfig;
import ar.edu.utn.frba.event.EstadoDonacionEvent;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.categoria.CategoriaRepositoryImp;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.enumeracion.*;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.donacion.*;
import ar.edu.utn.frba.domain.estadoDonaciones.Asignada;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "TEST_RABBIT_PORT", matches = ".+")
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:estados-rabbit;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop",
    "jwt.secret=clave-de-prueba-segura-de-mas-de-treinta-y-dos-caracteres"
})
class EstadosRabbitIntegrationTest {
    @Autowired RabbitTemplate rabbit;
    @Autowired DonacionRepository repository;
    @Autowired DonanteRepository donantes;
    @Autowired CategoriaRepositoryImp categorias;
    @Autowired PlatformTransactionManager tx;
    @Autowired ar.edu.utn.frba.event.notificaciones.NotificacionOutboxRepository avisos;
    @DynamicPropertySource static void rabbit(DynamicPropertyRegistry r) {
        r.add("spring.rabbitmq.port", () -> System.getenv("TEST_RABBIT_PORT"));
    }
    @Test void mensajesFueraDeOrdenSeReintentanYLosDuplicadosNoReviertenElEstado() throws Exception {
        var transaccion = new TransactionTemplate(tx);
        Long id = transaccion.execute(status -> {
            var donante = donantes.save(new Donante("Rabbit prueba", new MedioContacto(TipoMedio.EMAIL, "rabbit@example.invalid")));
            var categoria = new Categoria("Prueba Rabbit", false, false);
            var sub = categoria.agregarSubCategoria("Abrigos"); categorias.save(categoria);
            var donacion = new Donacion(donante, "Estados Rabbit");
            donacion.agregarBien(new BienDonado("Abrigos", BigDecimal.ONE, null, null, null, UnidadMedida.UNIDAD, sub));
            donacion = repository.save(donacion);
            var segmento = repository.saveSegmentadas(donacion, Segmentador.segmentarDonacion(donacion)).getFirst();
            segmento.transicionarA(new Asignada(), null); repository.saveSegmentadaIndividual(segmento);
            return segmento.getId();
        });
        var lista = evento(id, 1, "Lista Para Entregar");
        var entregada = evento(id, 3, "Entregada");
        enviar(entregada); enviar(lista); enviar(evento(id, 2, "En Traslado"));
        esperarVersion(id, 3, transaccion);
        enviar(entregada); enviar(lista); enviar(evento(id, 4, "Entregada"));
        esperarVersion(id, 4, transaccion);
        transaccion.executeWithoutResult(status -> {
            var segmento = repository.findSegmentadaById(id).orElseThrow();
            assertEquals("Entregada", segmento.getEstadoActual().getNombre());
            assertEquals(5, segmento.getHistorialDeEstados().size());
            assertEquals(2, avisos.findAll().stream().filter(e -> e.getRoutingKey().equals("notificacion.logistica")).count());
        });
    }
    @Test void conservaJsonInvalidoEnLaColaDeErrores() {
        rabbit.send("eventos", "logistica.estado", new Message("json inválido".getBytes(java.nio.charset.StandardCharsets.UTF_8), new MessageProperties()));
        assertNotNull(rabbit.receive(EstadosLogisticaRabbitConfig.ERRORES, 10000));
    }
    EstadoDonacionEvent evento(Long id, long version, String estado) {
        return new EstadoDonacionEvent(UUID.randomUUID().toString(), id, version, estado, Instant.now());
    }
    void enviar(EstadoDonacionEvent e) { rabbit.convertAndSend("eventos", "logistica.estado", e); }
    void esperarVersion(Long id, long version, TransactionTemplate transaccion) throws Exception {
        long limite = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(20);
        while (System.nanoTime() < limite) {
            boolean listo = Boolean.TRUE.equals(transaccion.execute(status -> {
                var s = repository.findSegmentadaById(id).orElseThrow();
                return s.getUltimaVersionLogistica() != null && s.getUltimaVersionLogistica() >= version;
            }));
            if (listo) return;
            Thread.sleep(100);
        }
        fail("No se consumió la versión " + version);
    }
}
