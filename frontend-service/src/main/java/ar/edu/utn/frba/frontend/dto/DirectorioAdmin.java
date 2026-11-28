package ar.edu.utn.frba.frontend.dto;

import java.util.Date;
import java.util.UUID;

public final class DirectorioAdmin {
    private DirectorioAdmin() {}

    public record Donante(UUID id, String nombre, String tipo, String email, Date ultimaInteraccion) {}
    public record Entidad(Long id, String nombre, String email, String ciudad) {}
}
