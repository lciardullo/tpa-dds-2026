package ar.edu.utn.frba.frontend.dto;

public record CambioPasswordForm(String email, String passwordActual, String passwordNueva, String confirmacion) { }
