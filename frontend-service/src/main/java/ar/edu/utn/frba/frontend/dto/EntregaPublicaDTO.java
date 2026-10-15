package ar.edu.utn.frba.frontend.dto;

// Entrega ya entregada, lista para mostrar en las tarjetas destacadas y en el mapa público de la landing.
// El JSON de este record lo lee static/js/index.js (nombres de campo: nombre, detalle, fecha, periodo, categoria, lat, lng).
public record EntregaPublicaDTO(
        String nombre,
        String detalle,
        String donante,
        String fecha,
        String fechaCorta,
        String periodo,
        String categoria,
        double lat,
        double lng,
        String fotoUrl) {
    public EntregaPublicaDTO(String nombre, String detalle, String donante, String fecha, String fechaCorta,
            String periodo, String categoria, double lat, double lng) {
        this(nombre, detalle, donante, fecha, fechaCorta, periodo, categoria, lat, lng, null);
    }
}
