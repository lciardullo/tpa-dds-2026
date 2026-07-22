package ar.edu.utn.frba.integration.planificador.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RoutingWebhookDto(
        @JsonProperty("event_id") String eventId,
        @JsonProperty("event_type") String eventType,
        @JsonProperty("request_id") String requestId,
        String timestamp,
        PlanningResultDto data,
        RoutingErrorDto error
) {
}
