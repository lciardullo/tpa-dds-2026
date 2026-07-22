package ar.edu.utn.frba.domain.donacion;

import lombok.Getter;

@Getter
public class Donacion {

    private Long id;
    private String descripcion;

    public Donacion(Long id, String descripcion) {
        this.id = id;
        this.descripcion = descripcion;
    }
}
