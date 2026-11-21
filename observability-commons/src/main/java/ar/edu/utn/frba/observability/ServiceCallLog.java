package ar.edu.utn.frba.observability;

import java.io.IOException;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

/** Logs transport outcomes without bodies, URLs, headers, tokens or provider errors. */
public class ServiceCallLog implements ClientHttpRequestInterceptor {
    private static final org.slf4j.Logger log = LoggerFactory.getLogger(ServiceCallLog.class);
    private final String destination;

    public ServiceCallLog(String destination) { this.destination = destination; }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        long start = System.nanoTime();
        var context = MDC.getCopyOfContextMap();
        try {
            var response = execution.execute(request, body);
            response(destination, request.getMethod().name(), response.getStatusCode().value(), start, context);
            return response;
        } catch (IOException | RuntimeException error) {
            failure(destination, request.getMethod().name(), error, start, context);
            throw error;
        }
    }

    public static void response(String destination, String method, int status, long start, Map<String, String> context) {
        withContext(context, () -> {
            var entry = status >= 400 ? log.atWarn() : log.atInfo();
            entry.log("Respuesta HTTP de servicio recibida: operation=service.http target_service={} method={} status={} outcome={} duration_ms={}",
                    destination, method, status, status >= 500 ? "error" : status >= 400 ? "rejected" : "success", elapsed(start));
        });
    }

    public static void failure(String destination, String method, Throwable error, long start, Map<String, String> context) {
        withContext(context, () -> log.warn("Fallo de comunicacion HTTP con servicio: operation=service.http target_service={} method={} outcome=error error_type={} duration_ms={}",
                destination, method, error.getClass().getSimpleName(), elapsed(start)));
    }

    private static void withContext(Map<String, String> context, Runnable action) {
        var previous = MDC.getCopyOfContextMap();
        try {
            if (context == null) MDC.clear(); else MDC.setContextMap(context);
            MDC.put("operation", "service.http");
            action.run();
        } finally {
            if (previous == null) MDC.clear(); else MDC.setContextMap(previous);
        }
    }

    private static long elapsed(long start) { return (System.nanoTime() - start) / 1_000_000; }
}
