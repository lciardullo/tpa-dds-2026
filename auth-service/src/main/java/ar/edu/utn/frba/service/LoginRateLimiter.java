package ar.edu.utn.frba.service;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {
    private static final int MAX_INTENTOS = 5;
    private static final Duration VENTANA = Duration.ofMinutes(15);
    private final ConcurrentHashMap<String, Intentos> intentosPorIp = new ConcurrentHashMap<>();

    public boolean permite(String ip) {
        Intentos intentos = intentosPorIp.get(ip);
        return intentos == null || intentos.venceEn().isBefore(Instant.now()) || intentos.cantidad() < MAX_INTENTOS;
    }

    public void registrarFallo(String ip) {
        intentosPorIp.compute(ip, (clave, actual) -> {
            if (actual == null || actual.venceEn().isBefore(Instant.now())) {
                return new Intentos(1, Instant.now().plus(VENTANA));
            }
            return new Intentos(actual.cantidad() + 1, actual.venceEn());
        });
    }

    public void registrarExito(String ip) {
        intentosPorIp.remove(ip);
    }

    private record Intentos(int cantidad, Instant venceEn) { }
}
