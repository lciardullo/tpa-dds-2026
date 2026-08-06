package ar.edu.utn.frba.domain.categoria;

import lombok.Getter;
import lombok.Setter;
import java.util.Objects;

@Getter
public class SubCategoria {
    @Setter private Long id;
    private final String nombre;
    private final Categoria categoria;

    SubCategoria(String nombre, Categoria categoria) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre de la subcategoria es obligatorio");
        this.nombre = nombre.trim();
        this.categoria = Objects.requireNonNull(categoria, "La categoria es obligatoria");
    }

    public boolean requiereEstado() { return categoria.isRequiereEstado(); }
    public boolean requiereFechaVencimiento() { return categoria.isRequiereFechaVencimiento(); }

    @Override public boolean equals(Object o) {
        return this == o || o instanceof SubCategoria otra
                && nombre.equalsIgnoreCase(otra.nombre) && categoria.equals(otra.categoria);
    }
    @Override public int hashCode() { return Objects.hash(nombre.toLowerCase(), categoria); }
}
