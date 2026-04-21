package ar.edu.utn.frba.domain.donante;

import lombok.Getter;

@Getter
public class Representante {

    private String nombre;

    public Representante(String nombre) {
        this.nombre = nombre;
    }
}