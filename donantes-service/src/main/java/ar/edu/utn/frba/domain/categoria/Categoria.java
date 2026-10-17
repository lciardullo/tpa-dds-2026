package ar.edu.utn.frba.domain.categoria;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Collections;

@Getter
@Entity
@Table(name = "categoria")
public class Categoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter private Long id;
    @Column(nullable = false, unique = true)
    private String nombre;
    @Column(nullable = false)
    private boolean requiereEstado;
    @Column(nullable = false)
    private boolean requiereFechaVencimiento;
    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SubCategoria> subCategorias = new ArrayList<>();

    protected Categoria() {
    }

    public Categoria(String nombre, boolean requiereEstado, boolean requiereFechaVencimiento) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre de la categoria es obligatorio");
        this.nombre = nombre.trim();
        this.requiereEstado = requiereEstado;
        this.requiereFechaVencimiento = requiereFechaVencimiento;
    }

    public SubCategoria agregarSubCategoria(String nombre) {
        SubCategoria subCategoria = new SubCategoria(nombre, this);
        if (subCategorias.stream().anyMatch(sub -> sub.getNombre().equalsIgnoreCase(subCategoria.getNombre())))
            throw new IllegalArgumentException("La subcategoria ya existe en la categoria");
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
