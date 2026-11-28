package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.event.outbox.IncentivosOutboxEntry;
import ar.edu.utn.frba.event.notificaciones.NotificacionOutboxEntry;
import ar.edu.utn.frba.observability.TraceContext;
import io.opentelemetry.api.trace.*;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
class OutboxTracePersistenceTest {
    @Autowired EntityManager entityManager;
    @Test void contextSurvivesDatabaseReloadForIncentivesAndNotifications() {
        String traceId = "0123456789abcdef0123456789abcdef";
        var span = Span.wrap(SpanContext.create(traceId, "0123456789abcdef", TraceFlags.getSampled(), TraceState.getDefault()));
        IncentivosOutboxEntry incentive;
        NotificacionOutboxEntry notification;
        try (var scope = span.makeCurrent()) {
            incentive = new IncentivosOutboxEntry("PERFIL");
            notification = new NotificacionOutboxEntry("notification", "{}");
            entityManager.persist(incentive);
            entityManager.persist(notification);
        }
        entityManager.flush();
        entityManager.clear();
        var restored = entityManager.find(IncentivosOutboxEntry.class, incentive.getId());
        var restoredNotification = entityManager.find(NotificacionOutboxEntry.class, notification.getId());
        assertNotNull(restored.getCreadoEn());
        assertEquals(restored.getTraceParent(), restoredNotification.getTraceParent());
        try (var scope = TraceContext.restore(restored.getTraceParent())) {
            assertEquals(traceId, Span.current().getSpanContext().getTraceId());
        }
        assertFalse(Span.current().getSpanContext().isValid());
    }
}

