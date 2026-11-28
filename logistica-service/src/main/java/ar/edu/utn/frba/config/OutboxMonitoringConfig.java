package ar.edu.utn.frba.config;

import ar.edu.utn.frba.observability.OutboxMetrics;
import com.mongodb.client.MongoClient;
import org.bson.Document;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OutboxMonitoringConfig {
    @Bean(destroyMethod = "close")
    public OutboxMetrics outboxMetrics(MongoClient mongo, @Value("${mongodb.database}") String database) {
        var db = mongo.getDatabase(database);
        return new OutboxMetrics(Map.of(
            "estados", () -> {
                var row = db.getCollection("entregas").aggregate(List.of(
                    new Document("$unwind", "$estadosPendientes"),
                    new Document("$group", new Document("_id", null).append("pending", new Document("$sum", 1))
                        .append("oldest", new Document("$min", "$estadosPendientes.ocurridoEn"))
                        .append("attempts", new Document("$max", "$outboxIntentos"))))).first();
                if (row == null) return new OutboxMetrics.Snapshot(0, 0, 0);
                var oldest = row.getDate("oldest");
                return new OutboxMetrics.Snapshot(((Number)row.get("pending")).longValue(),
                    oldest == null ? 0 : (System.currentTimeMillis() - oldest.getTime()) / 1000.0,
                    row.get("attempts") instanceof Number number ? number.longValue() : 0);
            },
            "planning", () -> {
                var row = db.getCollection("solicitudes_planificacion").aggregate(List.of(
                    new Document("$group", new Document("_id", null).append("pending", new Document("$sum", 1))
                        .append("oldest", new Document("$min", "$creadaEn"))))).first();
                if (row == null) return new OutboxMetrics.Snapshot(0, 0, 0);
                var oldest = row.getDate("oldest");
                return new OutboxMetrics.Snapshot(((Number)row.get("pending")).longValue(),
                    oldest == null ? 0 : (System.currentTimeMillis() - oldest.getTime()) / 1000.0, 0);
            }
        ));
    }
}

