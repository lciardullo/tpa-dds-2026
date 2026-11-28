package ar.edu.utn.frba.observability;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.common.AttributeKey;
import java.util.Map;
import java.util.function.Supplier;

/** Read-only snapshots; identifiers and payloads never become metric labels. */
public final class OutboxMetrics implements AutoCloseable {
    public record Snapshot(long pending, double oldestAgeSeconds, long maxAttempts) {}
    private final io.opentelemetry.api.metrics.BatchCallback callback;
    public OutboxMetrics(Map<String, Supplier<Snapshot>> sources) {
        var meter = GlobalOpenTelemetry.getMeter("donatrack.outbox");
        var pending = meter.gaugeBuilder("donatrack.outbox.pending").ofLongs().buildObserver();
        var oldest = meter.gaugeBuilder("donatrack.outbox.oldest.age").setUnit("s").buildObserver();
        var attempts = meter.gaugeBuilder("donatrack.outbox.attempts.max").ofLongs().buildObserver();
        var available = meter.gaugeBuilder("donatrack.outbox.scrape.success").ofLongs().buildObserver();
        callback = meter.batchCallback(() -> sources.forEach((name, supplier) -> {
            var labels = Attributes.of(AttributeKey.stringKey("outbox"), name);
            try {
                var snapshot = supplier.get();
                pending.record(snapshot.pending(), labels);
                oldest.record(Math.max(0, snapshot.oldestAgeSeconds()), labels);
                attempts.record(snapshot.maxAttempts(), labels);
                available.record(1, labels);
            } catch (RuntimeException error) {
                available.record(0, labels);
            }
        }), pending, oldest, attempts, available);
    }
    @Override public void close() { callback.close(); }
}
