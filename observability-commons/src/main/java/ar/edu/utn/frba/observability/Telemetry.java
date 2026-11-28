package ar.edu.utn.frba.observability;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.common.AttributeKey;
import java.util.concurrent.ConcurrentHashMap;

/** Uses the agent's global SDK; no second SDK or exporter is installed by the applications. */
public final class Telemetry {
    private Telemetry() {}
    private static final ConcurrentHashMap<String, io.opentelemetry.api.metrics.DoubleHistogram> DURATIONS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, io.opentelemetry.api.metrics.LongCounter> COUNTERS = new ConcurrentHashMap<>();
    public static void duration(String name, String operation, String outcome, double seconds) {
        DURATIONS.computeIfAbsent(name, key -> GlobalOpenTelemetry.getMeter("donatrack.business")
            .histogramBuilder(key).setUnit("s")
            .setExplicitBucketBoundariesAdvice(java.util.List.of(0.005, 0.01, 0.025, 0.05, 0.1, 0.25, 0.5, 1.0, 2.5, 5.0, 10.0, 30.0, 60.0, 300.0))
            .build()).record(seconds, attributes(operation, outcome));
    }
    public static void count(String name, String operation, String outcome, long count) {
        COUNTERS.computeIfAbsent(name, key -> GlobalOpenTelemetry.getMeter("donatrack.business").counterBuilder(key).build())
            .add(count, attributes(operation, outcome));
    }
    public static void stage(String operation, Runnable action) {
        var span = GlobalOpenTelemetry.getTracer("donatrack.business").spanBuilder(operation).startSpan();
        long start = System.nanoTime();
        String outcome = "success";
        try (var scope = span.makeCurrent()) {
            action.run();
        } catch (RuntimeException error) {
            outcome = "error";
            span.setStatus(io.opentelemetry.api.trace.StatusCode.ERROR);
            span.setAttribute("error.type", error.getClass().getSimpleName());
            throw error;
        } finally {
            duration("donatrack.stage.duration", operation, outcome, (System.nanoTime() - start) / 1e9);
            span.end();
        }
    }
    private static Attributes attributes(String operation, String outcome) {
        return Attributes.of(AttributeKey.stringKey("operation"), operation, AttributeKey.stringKey("outcome"), outcome);
    }
}

