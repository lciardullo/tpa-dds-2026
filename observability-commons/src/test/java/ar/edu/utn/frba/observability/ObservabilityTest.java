package ar.edu.utn.frba.monitoring;

import ar.edu.utn.frba.observability.*;

import io.opentelemetry.api.GlobalOpenTelemetry;
import io.opentelemetry.api.trace.Span;
import io.opentelemetry.sdk.OpenTelemetrySdk;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.export.SimpleSpanProcessor;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import org.junit.jupiter.api.*;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ObservabilityTest {
    static InMemorySpanExporter exporter;
    static SdkTracerProvider provider;
    @BeforeAll static void setup() {
        exporter = InMemorySpanExporter.create();
        provider = SdkTracerProvider.builder().addSpanProcessor(SimpleSpanProcessor.create(exporter)).build();
        GlobalOpenTelemetry.resetForTest();
        OpenTelemetrySdk.builder().setTracerProvider(provider).buildAndRegisterGlobal();
    }
    @AfterAll static void close() { provider.close(); GlobalOpenTelemetry.resetForTest(); }
    @BeforeEach void reset() { exporter.reset(); }
    static <T> T proxy(T target) {
        var factory = new AspectJProxyFactory(target);
        factory.setProxyTargetClass(true);
        factory.addAspect(new BusinessOperationAspect(List.of()));
        return factory.getProxy();
    }
    @Test void resumesEndedParentAndRestoresCallingContext() {
        Span original = GlobalOpenTelemetry.getTracer("test").spanBuilder("creation").startSpan();
        String captured;
        try (var scope = original.makeCurrent()) { captured = TraceContext.capture(); }
        original.end();
        Span scheduler = GlobalOpenTelemetry.getTracer("test").spanBuilder("scheduler").startSpan();
        try (var scope = scheduler.makeCurrent()) {
            var service = proxy(new FixtureService(captured));
            assertEquals(17L, service.create(17L, "password-do-not-export"));
            assertEquals(scheduler.getSpanContext().getSpanId(), Span.current().getSpanContext().getSpanId());
        }
        scheduler.end();
        var operation = exporter.getFinishedSpanItems().stream().filter(s -> s.getName().equals("FixtureService.create")).findFirst().orElseThrow();
        assertEquals(original.getSpanContext().getTraceId(), operation.getTraceId());
        assertEquals(original.getSpanContext().getSpanId(), operation.getParentSpanId());
        assertEquals(1, operation.getLinks().size());
        assertFalse(operation.getAttributes().toString().contains("password-do-not-export"));
        assertEquals("17", operation.getAttributes().get(io.opentelemetry.api.common.AttributeKey.stringKey("business.id")));
    }
    @Test void technicalErrorIsRecordedWithoutLeakingMessageAndRethrown() {
        var fixture = proxy(new FixtureService(null));
        var error = assertThrows(IllegalStateException.class, fixture::fail);
        assertEquals("secret-response-body", error.getMessage());
        var span = exporter.getFinishedSpanItems().getFirst();
        assertEquals(io.opentelemetry.api.trace.StatusCode.ERROR, span.getStatus().getStatusCode());
        assertFalse(span.getEvents().toString().contains("secret-response-body"));
        assertFalse(Span.current().getSpanContext().isValid());
    }
    @Test void returnedHttpFailureIsNotReportedAsSuccess() {
        var controller = proxy(new FixtureController());
        assertEquals(502, controller.failure().getStatusCode().value());
        var span = exporter.getFinishedSpanItems().getFirst();
        assertEquals(io.opentelemetry.api.trace.StatusCode.ERROR, span.getStatus().getStatusCode());
        assertEquals("error", span.getAttributes().get(io.opentelemetry.api.common.AttributeKey.stringKey("business.outcome")));
    }
    @Test void successfulOperationsStaySilentAtInfoButStillCreateSpans() {
        var logger = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(BusinessOperationAspect.class);
        var previousLevel = logger.getLevel();
        var appender = new ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent>();
        appender.start();
        logger.addAppender(appender);
        logger.setLevel(ch.qos.logback.classic.Level.INFO);
        try {
            assertEquals(17L, proxy(new FixtureService(null)).create(17L, "private"));
            assertTrue(appender.list.isEmpty(), "A successful method must not flood INFO logs");
            var span = exporter.getFinishedSpanItems().getFirst();
            assertEquals("FixtureService.create", span.getName());
            assertEquals("success", span.getAttributes().get(io.opentelemetry.api.common.AttributeKey.stringKey("business.outcome")));
        } finally {
            logger.setLevel(previousLevel);
            logger.detachAppender(appender);
            appender.stop();
        }
    }
    @Test void businessBoundaryLogsOneHumanEventWithRecordIdAndNoRequestSecrets() {
        var logger = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(BusinessOperationAspect.class);
        var previousLevel = logger.getLevel();
        var appender = new ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent>() {
            @Override protected void append(ch.qos.logback.classic.spi.ILoggingEvent event) {
                event.prepareForDeferredProcessing();
                super.append(event);
            }
        };
        appender.start(); logger.addAppender(appender); logger.setLevel(ch.qos.logback.classic.Level.INFO);
        try {
            assertEquals(17L, proxy(new FixtureService(null)).alta(17L, "private-password").id());
            assertEquals(1, appender.list.size());
            String message = appender.list.getFirst().getFormattedMessage();
            assertTrue(message.contains("Donante creado"));
            assertEquals("Donante creado (ID 17)", message);
            assertEquals("donor.created", appender.list.getFirst().getMDCPropertyMap().get("event"));
            assertNotNull(appender.list.getFirst().getMDCPropertyMap().get("trace_id"));
            assertFalse(message.contains("private-password"));
            assertFalse(message.contains("FixtureService"));
            assertThrows(IllegalArgumentException.class, () -> proxy(new FixtureService(null)).alta(-1L, "private-password"));
            assertEquals(1, appender.list.stream().filter(e -> e.getLevel() == ch.qos.logback.classic.Level.INFO).count());
            assertEquals(ch.qos.logback.classic.Level.ERROR, appender.list.getLast().getLevel());
        } finally {
            logger.setLevel(previousLevel); logger.detachAppender(appender); appender.stop();
        }
    }
    @Test void legacyContextDoesNotDetachCurrentTrace() {
        Span current = GlobalOpenTelemetry.getTracer("test").spanBuilder("legacy").startSpan();
        try (var scope = current.makeCurrent(); var restored = TraceContext.restore(null)) {
            assertEquals(current.getSpanContext(), Span.current().getSpanContext());
        }
        current.end();
    }
    @Test void rejectedBusinessInputIsNotTechnicalFailure() {
        var fixture = proxy(new FixtureService(null));
        assertThrows(IllegalArgumentException.class, fixture::reject);
        var span = exporter.getFinishedSpanItems().getFirst();
        assertEquals("rejected", span.getAttributes().get(io.opentelemetry.api.common.AttributeKey.stringKey("business.outcome")));
        assertNotEquals(io.opentelemetry.api.trace.StatusCode.ERROR, span.getStatus().getStatusCode());
    }
    @Test void autoConfigurationWorksWithNoOptionalResolvers() {
        new org.springframework.boot.test.context.runner.ApplicationContextRunner()
            .withConfiguration(org.springframework.boot.autoconfigure.AutoConfigurations.of(ObservabilityAutoConfiguration.class))
            .withBean(FixtureService.class, () -> new FixtureService(null))
            .run(context -> {
                assertNull(context.getStartupFailure());
                assertEquals(2L, context.getBean(FixtureService.class).create(2L, "private"));
                assertFalse(exporter.getFinishedSpanItems().isEmpty());
            });
    }
    @Test void malformedStoredContextRetainsCurrentTrace() {
        Span current = GlobalOpenTelemetry.getTracer("test").spanBuilder("current").startSpan();
        try (var scope = current.makeCurrent(); var restored = TraceContext.restore("invalid")) {
            assertEquals(current.getSpanContext(), Span.current().getSpanContext());
        }
        current.end();
    }
    @Test void errorLogKeepsResumedTraceUntilAfterTheCatchBlock() {
        Span original = GlobalOpenTelemetry.getTracer("test").spanBuilder("origin").startSpan();
        String parent;
        try (var scope = original.makeCurrent()) { parent = TraceContext.capture(); }
        original.end();
        var captured = new java.util.ArrayList<String>();
        var logger = (ch.qos.logback.classic.Logger) org.slf4j.LoggerFactory.getLogger(BusinessOperationAspect.class);
        var appender = new ch.qos.logback.core.AppenderBase<ch.qos.logback.classic.spi.ILoggingEvent>() {
            @Override protected void append(ch.qos.logback.classic.spi.ILoggingEvent event) {
                if (event.getLevel() == ch.qos.logback.classic.Level.ERROR) captured.add(Span.current().getSpanContext().getTraceId());
            }
        };
        appender.start();
        logger.addAppender(appender);
        Span incoming = GlobalOpenTelemetry.getTracer("test").spanBuilder("callback").startSpan();
        try (var scope = incoming.makeCurrent()) {
            assertThrows(IllegalStateException.class, () -> proxy(new FixtureService(parent)).fail());
            assertEquals(incoming.getSpanContext(), Span.current().getSpanContext());
        } finally {
            logger.detachAppender(appender);
            appender.stop();
            incoming.end();
        }
        assertEquals(java.util.List.of(original.getSpanContext().getTraceId()), captured);
    }
    @Service public static class FixtureService implements TraceParentSource {
        final String parent;
        public FixtureService(String parent) { this.parent = parent; }
        public String observationTraceParent() { return parent; }
        public Long create(Long id, String password) { return id; }
        @FlowLog(event = "donor.created", value = "Donante creado")
        public IdResult alta(Long id, String password) {
            if (id < 0) throw new IllegalArgumentException("private-password");
            return new IdResult(id);
        }
        public void fail() { throw new IllegalStateException("secret-response-body"); }
        public void reject() { throw new IllegalArgumentException("invalid"); }
    }
    public record IdResult(Long id) { }
    @RestController public static class FixtureController {
        public ResponseEntity<Void> failure() { return ResponseEntity.status(502).build(); }
    }
}

