package ar.edu.utn.frba.config;

import ar.edu.utn.frba.observability.OutboxMetrics;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class OutboxMonitoringConfig {
    @Bean(destroyMethod = "close")
    public OutboxMetrics outboxMetrics(JdbcTemplate jdbc) {
        return new OutboxMetrics(Map.of("envios", () -> jdbc.queryForObject(
            "SELECT COUNT(*), COALESCE(MAX(intentos_envio), 0), "
            + "COALESCE(MAX(TIMESTAMPDIFF(SECOND, fecha_creacion, UTC_TIMESTAMP())), 0) "
            + "FROM notificacion WHERE estado_envio = 'PENDIENTE'",
            (rs, row) -> new OutboxMetrics.Snapshot(rs.getLong(1), rs.getDouble(3), rs.getLong(2)))));
    }
}

