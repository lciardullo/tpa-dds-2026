package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.observability.ServiceCallLog;
import java.net.URI;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import static org.junit.jupiter.api.Assertions.*;

class ServiceCallLoggingTest {
    @Test void retainsCallerCorrelationAcrossReactiveResponseWithoutLeakingUrlOrBody() {
        var logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(ServiceCallLog.class);
        var contexts = new java.util.concurrent.CopyOnWriteArrayList<Map<String, String>>();
        var messages = new java.util.concurrent.CopyOnWriteArrayList<String>();
        var appender = new ch.qos.logback.core.AppenderBase<ch.qos.logback.classic.spi.ILoggingEvent>() {
            @Override protected void append(ch.qos.logback.classic.spi.ILoggingEvent entry) {
                messages.add(entry.getFormattedMessage()); contexts.add(MDC.getCopyOfContextMap());
            }
        };
        appender.start(); logger.addAppender(appender);
        var previous = MDC.getCopyOfContextMap();
        try {
            MDC.put("trace_id", "flow-trace");
            var request = ClientRequest.create(HttpMethod.POST, URI.create("http://auth-service/api/auth?token=private"))
                    .header("Authorization", "Bearer private").build();
            ServiceCallLogging.filter("auth-service").filter(request, ignored -> Mono.fromCallable(() ->
                    ClientResponse.create(HttpStatus.OK).body("private-body").build()).subscribeOn(Schedulers.boundedElastic())).block();
            assertEquals(1, messages.size());
            assertTrue(messages.getFirst().contains("auth-service respondió HTTP 200"));
            assertFalse(messages.getFirst().contains("private"));
            assertEquals("flow-trace", contexts.getFirst().get("trace_id"));
            assertEquals("flow-trace", MDC.get("trace_id"));
        } finally {
            if (previous == null) MDC.clear(); else MDC.setContextMap(previous);
            logger.detachAppender(appender); appender.stop();
        }
    }
}
