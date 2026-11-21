package ar.edu.utn.frba.frontend.config;

import ar.edu.utn.frba.observability.ServiceCallLog;
import org.slf4j.MDC;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import reactor.core.publisher.Mono;

public final class ServiceCallLogging {
    private ServiceCallLogging() { }

    public static ExchangeFilterFunction filter(String destination) {
        return (request, next) -> {
            long start = System.nanoTime();
            var context = MDC.getCopyOfContextMap();
            String target = destination == null ? request.url().getHost() : destination;
            return Mono.defer(() -> next.exchange(request))
                    .doOnNext(response -> ServiceCallLog.response(target, request.method().name(), response.statusCode().value(), start, context))
                    .doOnError(error -> ServiceCallLog.failure(target, request.method().name(), error, start, context));
        };
    }
}
