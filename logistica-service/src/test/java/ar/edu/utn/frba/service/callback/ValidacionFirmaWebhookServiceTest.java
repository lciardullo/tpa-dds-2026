package ar.edu.utn.frba.service.callback;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidacionFirmaWebhookServiceTest {

    @Test
    void deberiaValidarUnaFirmaCorrecta() {
        ValidacionFirmaWebhookService service = new ValidacionFirmaWebhookService("secret-test");
        String rawBody = "{\"event_type\":\"routing.completed\"}";
        String signature = "sha256=" + service.calcularFirmaHex(rawBody);

        ResultadoValidacionFirmaWebhook resultado = service.validar(rawBody, signature);

        assertTrue(resultado.valida());
    }

    @Test
    void deberiaRechazarFirmaFaltante() {
        ValidacionFirmaWebhookService service = new ValidacionFirmaWebhookService("secret-test");

        ResultadoValidacionFirmaWebhook resultado = service.validar("{}", null);

        assertEquals(false, resultado.valida());
        assertEquals(HttpStatus.UNAUTHORIZED, resultado.status());
        assertEquals("MISSING_SIGNATURE", resultado.code());
    }

    @Test
    void deberiaRechazarFirmaInvalida() {
        ValidacionFirmaWebhookService service = new ValidacionFirmaWebhookService("secret-test");

        ResultadoValidacionFirmaWebhook resultado = service.validar("{}", "sha256=firma-invalida");

        assertEquals(false, resultado.valida());
        assertEquals(HttpStatus.UNAUTHORIZED, resultado.status());
        assertEquals("INVALID_SIGNATURE", resultado.code());
    }
}
