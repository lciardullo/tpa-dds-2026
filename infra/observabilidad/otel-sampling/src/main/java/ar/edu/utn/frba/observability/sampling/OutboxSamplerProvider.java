package ar.edu.utn.frba.observability.sampling;

import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.SpanKind;
import io.opentelemetry.context.Context;
import io.opentelemetry.sdk.autoconfigure.spi.ConfigProperties;
import io.opentelemetry.sdk.autoconfigure.spi.traces.ConfigurableSamplerProvider;
import io.opentelemetry.sdk.trace.data.LinkData;
import io.opentelemetry.sdk.trace.samplers.Sampler;
import io.opentelemetry.sdk.trace.samplers.SamplingResult;

import java.util.List;
import java.util.Set;

public final class OutboxSamplerProvider implements ConfigurableSamplerProvider {
    // The Spring Scheduling instrumentation names these spans ClassName.methodName.
    private static final Set<String> OUTBOX_POLLS = Set.of(
            "EstadosOutboxDispatcher.despachar",
            "NotificacionOutboxDispatcher.despachar",
            "EnvioNotificacionesDispatcher.despachar",
            "PublicacionInsigniaDispatcher.despachar",
            "IncentivosOutboxScheduler.enviarPendientes"
    );

    @Override
    public String getName() {
        return "donatrack_outbox";
    }

    @Override
    public Sampler createSampler(ConfigProperties config) {
        Sampler regular = Sampler.traceIdRatioBased(config.getDouble("otel.traces.sampler.arg", 1.0));
        Sampler outbox = Sampler.traceIdRatioBased(0.05);
        return Sampler.parentBased(new Sampler() {
            @Override
            public SamplingResult shouldSample(Context parentContext, String traceId, String name,
                                               SpanKind kind, Attributes attributes, List<LinkData> links) {
                Sampler sampler = kind == SpanKind.INTERNAL && OUTBOX_POLLS.contains(name) ? outbox : regular;
                return sampler.shouldSample(parentContext, traceId, name, kind, attributes, links);
            }

            @Override
            public String getDescription() {
                return "DonaTrackRootSampler{regular=" + regular.getDescription() + ", outbox=5%}";
            }
        });
    }
}
