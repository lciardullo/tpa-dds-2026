package ar.edu.utn.frba.frontend.dto;

public record ChoferForm(String nombre, String apellido, String dni, String telefono) {
    public ChoferForm {
        nombre = obligatorio(nombre, "El nombre");
        apellido = obligatorio(apellido, "El apellido");
        dni = obligatorio(dni, "El DNI");
        telefono = obligatorio(telefono, "El teléfono");
    }

    private static String obligatorio(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException(campo + " es obligatorio.");
        return valor.trim();
    }
}
