package ar.edu.utn.frba.domain.categoria;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import java.util.Objects;

@Getter
@Entity
@Table(name = "subcategoria", uniqueConstraints = @UniqueConstraint(
        name = "uk_subcategoria_categoria_nombre", columnNames = {"categoria_id", "nombre"}))
public class SubCategoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter private Long id;
    @Column(nullable = false)
    private String nombre;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    protected SubCategoria() {
    }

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
