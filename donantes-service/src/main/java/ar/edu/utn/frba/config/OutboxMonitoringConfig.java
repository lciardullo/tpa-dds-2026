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
        return new OutboxMetrics(Map.of("incentivos", () -> snapshot(jdbc, "incentivos_outbox"),
            "notificaciones", () -> snapshot(jdbc, "notificaciones_outbox")));
    }
    private static OutboxMetrics.Snapshot snapshot(JdbcTemplate jdbc, String table) {
        // Table names are constants from this configuration, never request input.
        return jdbc.queryForObject("SELECT COUNT(*), COALESCE(MAX(intentos), 0), "
            + "COALESCE(MAX(TIMESTAMPDIFF(SECOND, COALESCE(creado_en, proximo_intento), UTC_TIMESTAMP())), 0) FROM " + table + " WHERE enviado = false",
            (rs, row) -> new OutboxMetrics.Snapshot(rs.getLong(1), rs.getDouble(3), rs.getLong(2)));
    }
}

