package ar.edu.utn.frba.config;

import ar.edu.utn.frba.event.outbox.EstadosOutboxStore;
import ar.edu.utn.frba.repositories.entrega.imp.EntregaRepositoryImp;
import ar.edu.utn.frba.repositories.planificacion.imp.SolicitudPlanificacionPendienteRepositoryImp;
import ar.edu.utn.frba.domain.entrega.Entrega;
import io.opentelemetry.api.trace.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "TEST_MONGO_URI", matches = ".+")
class ObservabilityMongoIntegrationTest {
    @Test void persistsTraceWithDeliveryOutboxAndPlanningRequest() {
        String database = "observability_test_" + UUID.randomUUID().toString().replace("-", "");
        try (var client = new MongoConfig().mongoClient(System.getenv("TEST_MONGO_URI"))) {
            try {
                var datastore = new MongoConfig().datastore(client, database);
                var sequences = new MongoSequenceService(client, database);
                var deliveries = new EntregaRepositoryImp(datastore, sequences);
                var requests = new SolicitudPlanificacionPendienteRepositoryImp(datastore, client, database);
                String requestId = UUID.randomUUID().toString();
                String traceId = "0123456789abcdef0123456789abcdef";
                var parent = Span.wrap(SpanContext.create(traceId, "0123456789abcdef", TraceFlags.getSampled(), TraceState.getDefault()));
                try (var scope = parent.makeCurrent()) {
                    var delivery = new Entrega();
                    delivery.setIdDonacionSegmentada("42");
                    delivery.registrarEstadoDonacion("Entregada");
                    deliveries.save(delivery);
                    requests.save(requestId);
                }
                var event = new EstadosOutboxStore(client, database).tomar();
                assertNotNull(event);
                assertTrue(event.traceParent().contains(traceId));
                var observation = requests.observationByRequestId(requestId);
                assertNotNull(observation.createdAt());
                assertTrue(observation.traceParent().contains(traceId));
                var resolver = new PlanningTraceResolver(requests);
                // Only the actual business entry points are allowed to restore saved context.
                assertNull(resolver.traceParent(this, "other", new Object[]{requestId}));
            } finally {
                client.getDatabase(database).drop();
            }
        }
    }
}

