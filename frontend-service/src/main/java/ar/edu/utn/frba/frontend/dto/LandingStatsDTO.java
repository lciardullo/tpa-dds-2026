package ar.edu.utn.frba.frontend.dto;

// Valores ya formateados como texto: si un servicio no responde llega "-" y la landing igual se muestra.
public record LandingStatsDTO(
        String donacionesEntregadas,
        String entidadesActivas,
        String donantes,
        String camiones) {
}