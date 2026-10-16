package ar.edu.utn.frba.config;

import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.event.outbox.EstadosOutboxStore;
import ar.edu.utn.frba.repositories.entrega.imp.EntregaRepositoryImp;
import com.mongodb.client.MongoClient;
import dev.morphia.Datastore;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "TEST_MONGO_URI", matches = ".+")
class MongoEstadosOutboxIntegrationTest {
    MongoClient client;
    Datastore datastore;
    String database;
    EntregaRepositoryImp repository;
    EstadosOutboxStore store;

    @BeforeEach void iniciar() {
        database = "estados_test_" + UUID.randomUUID().toString().replace("-", "");
        client = new MongoConfig().mongoClient(System.getenv("TEST_MONGO_URI"));
        datastore = new MongoConfig().datastore(client, database);
        repository = new EntregaRepositoryImp(datastore, new MongoSequenceService(client, database));
        store = new EstadosOutboxStore(client, database);
    }
    @AfterEach void cerrar() { client.getDatabase(database).drop(); client.close(); }

    Entrega entrega() {
        return new Entrega(null, "7", "50", "101", new Direccion("Calle", "1", "Ciudad", "Provincia", 0d, 0d),
                1d, 1d, EstadoEntrega.EN_RUTA, null, null, false);
    }

    @Test void conservaRevisionYResolucionAlRecargarMongo() {
        var e = entrega(); e.setEstado(EstadoEntrega.ENTREGADA); e.setFechaEntrega(java.time.LocalDateTime.now());
        e.setComprobanteUrl("/imagenes/comprobante-previo.jpg");
        e.marcarComoNoRecibida("No llegó"); repository.save(e);
        var recuperada = repository.findById(e.getId()).orElseThrow();
        assertEquals(EstadoEntrega.EN_REVISION, recuperada.getEstado());
        assertEquals("No llegó", recuperada.getRevisiones().getFirst().getMotivo());
        assertEquals("/imagenes/comprobante-previo.jpg", recuperada.getRevisiones().getFirst().getComprobanteUrl());
        recuperada.resolverRevision(EstadoEntrega.REPLANIFICABLE, "Nuevo envío"); repository.save(recuperada);
        var resuelta = repository.findById(e.getId()).orElseThrow();
        assertEquals("Asignada", resuelta.getRevisiones().getFirst().getResolucion());
        assertEquals("Nuevo envío", resuelta.getRevisiones().getFirst().getMotivoResolucion());
        assertEquals(2, resuelta.getEstadosPendientes().size());
    }

    @Test void guardaEstadoYEventoJuntosYConservaPendienteTrasFalloDePublicacion() {
        var e = entrega(); e.registrarEstadoDonacion("En Traslado"); repository.save(e);
        var recargada = repository.findById(e.getId()).orElseThrow();
        assertEquals(EstadoEntrega.EN_RUTA, recargada.getEstado());
        assertEquals(1, recargada.getEstadosPendientes().size());
        assertEquals(1, recargada.getEstadosPendientes().getFirst().getVersion());
        var pendiente = store.tomar();
        assertNotNull(pendiente); assertEquals("En Traslado", pendiente.evento().estado());
        store.reintentar(pendiente, "RabbitMQ caído");
        assertNull(store.tomar());
        assertEquals(1, repository.findById(e.getId()).orElseThrow().getEstadosPendientes().size());
    }

    @Test void conservaFotosYPrivacidadAlGuardarEstadoYConfirmarElEvento() {
        var e = entrega(); e.setEstado(EstadoEntrega.ENTREGADA);
        String foto = "/imagenes/" + UUID.randomUUID() + ".jpg";
        e.setFotos(new java.util.ArrayList<>(java.util.List.of(foto))); e.setFotosPublicas(false); e.setComprobanteUrl(foto);
        e.registrarEstadoDonacion("Entregada"); repository.save(e);
        var pendiente = store.tomar(); assertNotNull(pendiente); store.confirmar(pendiente);
        var recuperada = repository.findById(e.getId()).orElseThrow();
        assertEquals(java.util.List.of(foto), recuperada.getFotos());
        assertFalse(recuperada.isFotosPublicas()); assertEquals(foto, recuperada.getComprobanteUrl());
        assertEquals(EstadoEntrega.ENTREGADA, recuperada.getEstado());
    }

    @Test void ackNoBorraEstadosNuevosYElGuardadoObsoletoNoResucitaEventos() {
        var e = entrega(); e.registrarEstadoDonacion("En Traslado"); repository.save(e);
        var pendiente = store.tomar();
        var actual = repository.findById(e.getId()).orElseThrow();
        actual.setEstado(EstadoEntrega.ENTREGADA); actual.registrarEstadoDonacion("Entregada"); repository.save(actual);
        // El guardado de negocio puede haber reemplazado la reserva. Otro intento sigue siendo seguro.
        store.confirmar(pendiente);
        var recargada = repository.findById(e.getId()).orElseThrow();
        if (recargada.getEstadosPendientes().size() == 2) {
            var nuevoIntento = store.tomar(); assertNotNull(nuevoIntento); store.confirmar(nuevoIntento);
        }
        recargada = repository.findById(e.getId()).orElseThrow();
        assertEquals(EstadoEntrega.ENTREGADA, recargada.getEstado());
        assertEquals("Entregada", recargada.getEstadosPendientes().getFirst().getEstado());
        assertEquals(2, recargada.getEstadosPendientes().getFirst().getVersion());
        assertThrows(java.util.ConcurrentModificationException.class, () -> repository.save(e));
    }

    @Test void noPermiteBorrarEntregaConEventosPendientes() {
        var e = entrega(); e.registrarEstadoDonacion("En Traslado"); repository.save(e);
        assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class, () -> repository.delete(e));
        assertTrue(repository.findById(e.getId()).isPresent());
    }

    @Test void migraRevisionDeEntregasExistentesAntesDeGuardarEventos() {
        var e = entrega(); repository.save(e);
        client.getDatabase(database).getCollection("entregas").updateOne(
                com.mongodb.client.model.Filters.eq("_id", e.getId()),
                com.mongodb.client.model.Updates.unset("revision"));
        new MongoConfig().datastore(client, database);
        var existente = repository.findById(e.getId()).orElseThrow();
        existente.registrarEstadoDonacion("En Traslado"); repository.save(existente);
        assertEquals("En Traslado", store.tomar().evento().estado());
    }

    @Test void conservaVersionesYEventosAlVolverAPlanificarElMismoSegmento() {
        var e = entrega(); e.setEstado(EstadoEntrega.PENDIENTE); e.registrarEstadoDonacion("Asignada"); repository.save(e);
        var nueva = entrega(); nueva.setEstado(EstadoEntrega.PENDIENTE); nueva.registrarEstadoDonacion("Lista Para Entregar");
        repository.save(nueva);
        assertEquals(e.getId(), nueva.getId());
        var guardada = repository.findById(e.getId()).orElseThrow();
        assertEquals(2, guardada.getEstadosPendientes().size());
        assertEquals(2, guardada.getEstadosPendientes().getLast().getVersion());
    }
}
