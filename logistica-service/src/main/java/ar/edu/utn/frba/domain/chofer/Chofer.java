package ar.edu.utn.frba.domain.chofer;

import lombok.Getter;

@Getter
public class Chofer {

    private String nombre;

    public Chofer(String nombre) {
        this.nombre = nombre;
    }
}
