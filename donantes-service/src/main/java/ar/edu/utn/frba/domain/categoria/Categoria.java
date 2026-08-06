package ar.edu.utn.frba.domain.categoria;

import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Collections;

@Getter
public class Categoria {
    @Setter private Long id;
    private final String nombre;
    private final boolean requiereEstado;
    private final boolean requiereFechaVencimiento;
    private final List<SubCategoria> subCategorias = new ArrayList<>();

    public Categoria(String nombre, boolean requiereEstado, boolean requiereFechaVencimiento) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre de la categoria es obligatorio");
        this.nombre = nombre.trim();
        this.requiereEstado = requiereEstado;
        this.requiereFechaVencimiento = requiereFechaVencimiento;
    }

    public SubCategoria agregarSubCategoria(String nombre) {
        if (subCategorias.stream().anyMatch(sub -> sub.getNombre().equalsIgnoreCase(nombre)))
            throw new IllegalArgumentException("La subcategoria ya existe en la categoria");
        SubCategoria subCategoria = new SubCategoria(nombre, this);
        subCategorias.add(subCategoria);
        return subCategoria;
    }

    public List<SubCategoria> getSubCategorias() {
        return Collections.unmodifiableList(subCategorias);
    }

    @Override public boolean equals(Object o) {
        return this == o || o instanceof Categoria otra && nombre.equalsIgnoreCase(otra.nombre);
    }
    @Override public int hashCode() { return Objects.hash(nombre.toLowerCase()); }
}
