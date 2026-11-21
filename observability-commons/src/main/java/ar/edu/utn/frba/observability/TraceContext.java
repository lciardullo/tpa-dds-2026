package ar.edu.utn.frba.observability;

import io.opentelemetry.api.trace.propagation.W3CTraceContextPropagator;
import io.opentelemetry.context.Context;
import io.opentelemetry.context.Scope;
import io.opentelemetry.context.propagation.TextMapGetter;
import java.util.HashMap;
import java.util.Map;

/** Serializes W3C context, never credentials or business payloads. Safe for old rows without context. */
public final class TraceContext {
    private TraceContext() {}
    private static final TextMapGetter<Map<String, String>> GETTER = new TextMapGetter<>() {
        public Iterable<String> keys(Map<String, String> carrier) { return carrier.keySet(); }
        public String get(Map<String, String> carrier, String key) { return carrier.get(key); }
    };
    public static String capture() {
        Map<String, String> headers = new HashMap<>();
        W3CTraceContextPropagator.getInstance().inject(Context.current(), headers, Map::put);
        return headers.get("traceparent");
    }
    public static Context extract(String parent) {
        if (parent == null || parent.isBlank()) return Context.current();
        Context extracted = W3CTraceContextPropagator.getInstance().extract(Context.root(), Map.of("traceparent", parent), GETTER);
        return io.opentelemetry.api.trace.Span.fromContext(extracted).getSpanContext().isValid() ? extracted : Context.current();
    }
    public static Scope restore(String parent) { return extract(parent).makeCurrent(); }
}

