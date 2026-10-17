package ar.edu.utn.frba.frontend.dto;

public record MisionCreateDTO(String tipo, String nombre, String descripcion, String categoria, int orden,
                              int objetivo, boolean activa, Insignia insignia) {
    public record Insignia(String nombre, String descripcion, String imagenBaseUrl) {}
}
