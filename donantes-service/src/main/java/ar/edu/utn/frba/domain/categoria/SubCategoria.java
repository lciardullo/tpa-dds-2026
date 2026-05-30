package ar.edu.utn.frba.domain.categoria;

import lombok.Getter;

import java.util.Objects;

@Getter
public class SubCategoria {
    private String nombre;
    private Boolean requiereEstado;
    private Boolean esPerecedero;

    public SubCategoria(String nombre, Boolean requiereEstado, Boolean esPerecedero) {
        this.nombre = nombre;
        this.requiereEstado = requiereEstado;
        this.esPerecedero = esPerecedero;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SubCategoria that)) return false;
        return Objects.equals(nombre, that.nombre)
                && Objects.equals(requiereEstado, that.requiereEstado)
                && Objects.equals(esPerecedero, that.esPerecedero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre, requiereEstado, esPerecedero);
    }

}

