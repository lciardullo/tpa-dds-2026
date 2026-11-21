package ar.edu.utn.frba.observability;

import java.io.IOException;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServiceCallLogTest {
    @Test void logsOneResponseOrFailureWithoutReadingSensitiveRequestOrResponseContent() throws Exception {
        var logger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(ServiceCallLog.class);
        var appender = new ch.qos.logback.core.read.ListAppender<ch.qos.logback.classic.spi.ILoggingEvent>();
        appender.start(); logger.addAppender(appender);
        try {
            var request = mock(HttpRequest.class);
            when(request.getMethod()).thenReturn(HttpMethod.POST);
            when(request.getURI()).thenReturn(URI.create("http://example.invalid/?token=private"));
            var execution = mock(ClientHttpRequestExecution.class);
            var response = mock(ClientHttpResponse.class);
            when(response.getStatusCode()).thenReturn(HttpStatus.OK);
            byte[] body = "password=private".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            when(execution.execute(request, body)).thenReturn(response);
            var interceptor = new ServiceCallLog("notificaciones-service");
            assertSame(response, interceptor.intercept(request, body, execution));
            assertEquals(1, appender.list.size());
            assertTrue(appender.list.getFirst().getFormattedMessage().contains("target_service=notificaciones-service"));
            assertTrue(appender.list.getFirst().getFormattedMessage().contains("outcome=success"));
            when(response.getStatusCode()).thenReturn(HttpStatus.INTERNAL_SERVER_ERROR);
            interceptor.intercept(request, body, execution);
            assertTrue(appender.list.getLast().getFormattedMessage().contains("outcome=error"));
            var failure = new IOException("private credentials and upstream body");
            when(execution.execute(request, body)).thenThrow(failure);
            assertSame(failure, assertThrows(IOException.class, () -> interceptor.intercept(request, body, execution)));
            assertEquals(3, appender.list.size());
            assertTrue(appender.list.getLast().getFormattedMessage().contains("error_type=IOException"));
            assertTrue(appender.list.stream().noneMatch(e -> e.getFormattedMessage().contains("private")));
            verify(response, never()).getBody();
            verify(request, never()).getHeaders();
        } finally { logger.detachAppender(appender); appender.stop(); }
    }
}
