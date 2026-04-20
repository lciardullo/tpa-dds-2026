package ar.edu.utn.frba.domain.categoria;

import lombok.Getter;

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

}

