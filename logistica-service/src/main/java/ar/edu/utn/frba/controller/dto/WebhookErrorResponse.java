package ar.edu.utn.frba.controller.dto;

public record WebhookErrorResponse(
        String code,
        String message
) {
}
