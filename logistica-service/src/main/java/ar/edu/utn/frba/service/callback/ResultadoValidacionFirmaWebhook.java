package ar.edu.utn.frba.service.callback;

import org.springframework.http.HttpStatus;

public record ResultadoValidacionFirmaWebhook(
        boolean valida,
        HttpStatus status,
        String code,
        String message
) {

    public static ResultadoValidacionFirmaWebhook ok() {
        return new ResultadoValidacionFirmaWebhook(true, HttpStatus.OK, null, null);
    }

    public static ResultadoValidacionFirmaWebhook error(HttpStatus status, String code, String message) {
        return new ResultadoValidacionFirmaWebhook(false, status, code, message);
    }
}
