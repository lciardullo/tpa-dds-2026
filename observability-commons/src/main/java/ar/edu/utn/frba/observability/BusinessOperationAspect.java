package ar.edu.utn.frba.observability;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.common.Attributes;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanBuilder;
import io.opentelemetry.api.trace.StatusCode;
import io.opentelemetry.context.Scope;
import java.util.List;
import java.util.UUID;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;

@Aspect
public class BusinessOperationAspect {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(BusinessOperationAspect.class);
    private static final class FailureLogState {
        int depth;
        final java.util.Set<Throwable> logged = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
    }
    private static final ThreadLocal<FailureLogState> FAILURES = ThreadLocal.withInitial(FailureLogState::new);
    private final java.util.function.Supplier<List<OperationContextResolver>> resolvers;
    public BusinessOperationAspect(List<OperationContextResolver> resolvers) { this(() -> resolvers); }
    public BusinessOperationAspect(java.util.function.Supplier<List<OperationContextResolver>> resolvers) { this.resolvers = resolvers; }

    @Around("execution(public * ar.edu.utn.frba..*(..)) && "
        + "(@within(org.springframework.stereotype.Service) || @within(org.springframework.web.bind.annotation.RestController) "
        + "|| within(ar.edu.utn.frba..client..*) || within(ar.edu.utn.frba..listener..*) "
        + "|| within(ar.edu.utn.frba..event..*) || execution(* *..AuthServiceAuthenticationProvider.authenticate(..))) "
        + "&& !within(ar.edu.utn.frba.observability..*) "
        + "&& !execution(* *.observationTraceParent(..)) "
        + "&& !execution(* *..*OutboxDispatcher.despachar(..))")
    public Object observe(ProceedingJoinPoint point) throws Throwable {
        String method = point.getSignature().getName();
        String operation = point.getTarget().getClass().getSimpleName() + "." + method;
        var concreteMethod = org.springframework.aop.support.AopUtils.getMostSpecificMethod(
                ((MethodSignature) point.getSignature()).getMethod(), point.getTarget().getClass());
        FlowLog flowLog = concreteMethod.getAnnotation(FlowLog.class);
        String parent = !method.equals("iniciar") && point.getTarget() instanceof TraceParentSource source ? source.observationTraceParent() : null;
        List<OperationContextResolver> available;
        try { available = resolvers.get(); } catch (RuntimeException ignored) { available = List.of(); }
        for (var resolver : available) {
            try {
                String candidate = resolver.traceParent(point.getTarget(), method, point.getArgs());
                if (candidate != null) { parent = candidate; break; }
            } catch (RuntimeException ignored) {
                // Telemetry lookup must never break the operation.
            }
        }
        SpanBuilder builder = GlobalOpenTelemetry.getTracer("donatrack.business").spanBuilder(operation);
        Span incoming = Span.current();
        if (parent != null) {
            builder.setParent(TraceContext.extract(parent));
            if (incoming.getSpanContext().isValid()) builder.addLink(incoming.getSpanContext());
        }
        Span span = builder.startSpan();
        FailureLogState failures = FAILURES.get();
        failures.depth++;
        span.setAttribute("business.operation", operation);
        var before = MDC.getCopyOfContextMap();
        long start = System.nanoTime();
        String outcome = "success";
        Scope observationScope = span.makeCurrent();
        try {
            MDC.put("trace_id", span.getSpanContext().getTraceId());
            MDC.put("span_id", span.getSpanContext().getSpanId());
            MDC.put("operation", operation);
            addIdentifiers(point, span);
            log.debug("operation={} outcome=started", operation);
            Object result = point.proceed();
            if (result instanceof ResponseEntity<?> response) {
                int status = response.getStatusCode().value();
                span.setAttribute("http.response.status_code", status);
                if (status >= 500) outcome = "error";
                else if (status >= 400) outcome = "rejected";
            }
            if ("error".equals(outcome)) span.setStatus(StatusCode.ERROR);
            addResultIdentifier(result, span);
            if (flowLog != null && "success".equals(outcome)) {
                span.setAttribute("business.event", flowLog.event());
                MDC.put("event", flowLog.event());
                MDC.put("operation", flowLog.event());
                log.info("{}: event={} outcome=success resource_id={} duration_ms={}", flowLog.value(),
                        flowLog.event(), MDC.get("result_id") == null ? MDC.get("id") : MDC.get("result_id"), elapsed(start));
            }
            if ("error".equals(outcome)) log.error("operation={} outcome={} duration_ms={}", operation, outcome, elapsed(start));
            else if ("rejected".equals(outcome)) log.warn("operation={} outcome={} duration_ms={}", operation, outcome, elapsed(start));
            else log.debug("operation={} outcome={} duration_ms={}", operation, outcome, elapsed(start));
            return result;
        } catch (Throwable error) {
            outcome = isRejection(error) ? "rejected" : "error";
            span.setAttribute("error.type", error.getClass().getSimpleName());
            // Do not export exception messages that may contain upstream bodies or credentials.
            RuntimeException safe = new RuntimeException(error.getClass().getSimpleName());
            safe.setStackTrace(error.getStackTrace());
            if ("error".equals(outcome)) {
                span.recordException(safe);
                span.setStatus(StatusCode.ERROR);
                if (failures.logged.add(error)) log.error("operation={} outcome=error error_type={} duration_ms={}", operation, error.getClass().getSimpleName(), elapsed(start), safe);
            } else log.warn("operation={} outcome=rejected error_type={} duration_ms={}", operation, error.getClass().getSimpleName(), elapsed(start));
            throw error;
        } finally {
            span.setAttribute("business.outcome", outcome);
            Telemetry.duration("donatrack.operation.duration", operation, outcome, (System.nanoTime() - start) / 1e9);
            span.end();
            observationScope.close();
            if (--failures.depth == 0) FAILURES.remove();
            if (before == null) MDC.clear(); else MDC.setContextMap(before);
        }
    }

    private static void addIdentifiers(ProceedingJoinPoint point, Span span) {
        var signature = (MethodSignature) point.getSignature();
        String[] names = signature.getParameterNames();
        if (names == null) return;
        Object[] args = point.getArgs();
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            Object value = args[i];
            if (!(name.equals("id") || name.endsWith("Id") || name.equals("trabajo")) || value == null) continue;
            if (!(value instanceof Number || value instanceof UUID || value instanceof String)) continue;
            String id = value.toString();
            if ((value instanceof Number || value instanceof UUID || value instanceof String) && id.matches("[a-zA-Z0-9_-]{1,80}")) {
                span.setAttribute("business." + name, id);
                MDC.put(name, id);
            }
        }
    }
    private static void addResultIdentifier(Object result, Span span) {
        if (result instanceof ResponseEntity<?> response) result = response.getBody();
        if (result == null) return;
        Object id = result;
        if (!(id instanceof Number || id instanceof UUID)) {
            try { id = result.getClass().getMethod(result.getClass().isRecord() ? "id" : "getId").invoke(result); }
            catch (ReflectiveOperationException ignored) { return; }
        }
        if (id != null && (id instanceof Number || id instanceof UUID || id instanceof String)
                && id.toString().matches("[a-zA-Z0-9_-]{1,80}")) {
            span.setAttribute("business.result.id", id.toString());
            MDC.put("result_id", id.toString());
        }
    }
    private static boolean isRejection(Throwable error) {
        String name = error.getClass().getSimpleName();
        return error instanceof IllegalArgumentException || name.equals("BusinessException")
            || name.contains("NotFound") || name.contains("BadCredentials") || name.contains("Disabled")
            || name.contains("Locked") || name.contains("AccessDenied");
    }
    private static long elapsed(long start) { return (System.nanoTime() - start) / 1_000_000; }
}

