package ar.edu.utn.frba.repositories.planificacion.imp;

import ar.edu.utn.frba.domain.planificacion.SolicitudPlanificacionPendiente;
import ar.edu.utn.frba.repositories.planificacion.Interface.SolicitudPlanificacionPendienteRepository;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.Updates;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Set;

@Repository
public class SolicitudPlanificacionPendienteRepositoryImp implements SolicitudPlanificacionPendienteRepository {

    private final Datastore datastore;
    private final MongoCollection<Document> solicitudes;

    public SolicitudPlanificacionPendienteRepositoryImp(
            Datastore datastore,
            MongoClient mongoClient,
            @Value("${mongodb.database}") String database) {
        this.datastore = datastore;
        this.solicitudes = mongoClient.getDatabase(database).getCollection("solicitudes_planificacion");
    }

    @Override
    public void save(String requestId) {
        if (requestId != null && !requestId.isBlank()) {
            datastore.save(new SolicitudPlanificacionPendiente(requestId, ar.edu.utn.frba.observability.TraceContext.capture()));
        }
    }

    @Override
    public Observation observationByRequestId(String requestId) {
        var doc = solicitudes.find(com.mongodb.client.model.Filters.eq("_id", requestId)).first();
        if (doc == null) return null;
        var created = doc.getDate("creadaEn");
        return new Observation(doc.getString("traceParent"), created == null ? null : created.toInstant());
    }

    @Override
    public void deleteByRequestId(String requestId) {
        if (requestId != null && !requestId.isBlank()) {
            solicitudes.deleteOne(com.mongodb.client.model.Filters.eq("_id", requestId));
        }
    }

    @Override
    public Set<String> findAllRequestIds() {
        return datastore.find(SolicitudPlanificacionPendiente.class)
                .filter(Filters.eq("estado", "PENDIENTE"))
                .iterator()
                .toList()
                .stream()
                .map(SolicitudPlanificacionPendiente::getRequestId)
                .collect(java.util.stream.Collectors.toSet());
    }

    @Override
    public boolean claimByRequestId(String requestId) {
        if (requestId == null || requestId.isBlank()) {
            return false;
        }

        return solicitudes.findOneAndUpdate(
                com.mongodb.client.model.Filters.and(
                        com.mongodb.client.model.Filters.eq("_id", requestId),
                        com.mongodb.client.model.Filters.eq("estado", "PENDIENTE")
                ),
                Updates.combine(
                        Updates.set("estado", "PROCESANDO"),
                        Updates.set("actualizadaEn", LocalDateTime.now())
                ),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)
        ) != null;
    }

    @Override
    public void releaseClaim(String requestId) {
        if (requestId != null && !requestId.isBlank()) {
            solicitudes.updateOne(
                    com.mongodb.client.model.Filters.and(
                            com.mongodb.client.model.Filters.eq("_id", requestId),
                            com.mongodb.client.model.Filters.eq("estado", "PROCESANDO")
                    ),
                    Updates.combine(
                            Updates.set("estado", "PENDIENTE"),
                            Updates.set("actualizadaEn", LocalDateTime.now())
                    )
            );
        }
    }
}
