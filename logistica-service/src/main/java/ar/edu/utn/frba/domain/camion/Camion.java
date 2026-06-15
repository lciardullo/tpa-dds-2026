package ar.edu.utn.frba.domain.camion;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Camion {

    private Long id;
    private String patente;
    private int capacidadVolumenM3;
    private int alturaM;
    private int capacidadCargaKg;
    private boolean activo;

    public Camion(String patente, int capacidadVolumenM3, int alturaM, int capacidadCargaKg) {
        this.patente = patente;
        this.capacidadVolumenM3 = capacidadVolumenM3;
        this.alturaM = alturaM;
        this.capacidadCargaKg = capacidadCargaKg;
        this.activo = true;
    }

    public void darDeBaja() {
        this.activo = false;
    }
}
