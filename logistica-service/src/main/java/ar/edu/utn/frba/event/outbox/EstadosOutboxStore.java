package ar.edu.utn.frba.event.outbox;

import ar.edu.utn.frba.event.EstadoDonacionEvent;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.*;
import org.bson.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

@Repository
public class EstadosOutboxStore {
    private final MongoCollection<Document> entregas;
    public EstadosOutboxStore(MongoClient client, @Value("${mongodb.database}") String database) {
        entregas = client.getDatabase(database).getCollection("entregas");
    }
    public record Pendiente(Long entregaId, String lease, int intentos, EstadoDonacionEvent evento, String traceParent) {
        public Pendiente(Long entregaId, String lease, int intentos, EstadoDonacionEvent evento) {
            this(entregaId, lease, intentos, evento, null);
        }
    }

    public Pendiente tomar() {
        String lease = UUID.randomUUID().toString();
        var doc = entregas.findOneAndUpdate(and(exists("estadosPendientes.0"),
                        or(exists("outboxDisponibleEn", false), lte("outboxDisponibleEn", Date.from(Instant.now())))),
                combine(set("outboxLease", lease), set("outboxDisponibleEn", Date.from(Instant.now().plusSeconds(30))), inc("revision", 1L)),
                new FindOneAndUpdateOptions().sort(Sorts.ascending("estadosPendientes.0.version")).returnDocument(ReturnDocument.AFTER));
        if (doc == null) return null;
        var e = doc.getList("estadosPendientes", Document.class).getFirst();
        return new Pendiente(((Number) doc.get("_id")).longValue(), lease, doc.getInteger("outboxIntentos", 0),
                new EstadoDonacionEvent(e.getString("eventoId"), ((Number) e.get("segmentoId")).longValue(),
                        ((Number) e.get("version")).longValue(), e.getString("estado"), e.getDate("ocurridoEn").toInstant(), e.getString("detalleNotificacion")), e.getString("traceParent"));
    }

    public void confirmar(Pendiente p) {
        // Cambia solo la cabecera de la lista. La revisión invalida cualquier copia de negocio anterior al ACK.
        entregas.updateOne(and(eq("_id", p.entregaId()), eq("outboxLease", p.lease()),
                        eq("estadosPendientes.0.eventoId", p.evento().eventoId())),
                combine(popFirst("estadosPendientes"), unset("outboxLease"), unset("outboxUltimoError"),
                        set("outboxIntentos", 0), set("outboxDisponibleEn", Date.from(Instant.now())), inc("revision", 1L)));
    }

    public void reintentar(Pendiente p, String error) {
        int intentos = p.intentos() + 1;
        long demora = Math.min(300, 2L << Math.min(intentos, 7));
        entregas.updateOne(and(eq("_id", p.entregaId()), eq("outboxLease", p.lease())),
                combine(set("outboxIntentos", intentos), unset("outboxLease"),
                        set("outboxDisponibleEn", Date.from(Instant.now().plusSeconds(demora))),
                        set("outboxUltimoError", error.substring(0, Math.min(500, error.length())))));
    }
}
