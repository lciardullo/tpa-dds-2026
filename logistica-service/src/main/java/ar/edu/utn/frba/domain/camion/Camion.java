package ar.edu.utn.frba.domain.camion;

import ar.edu.utn.frba.domain.chofer.Chofer;
import lombok.Getter;

@Getter
public class Camion {

    private String patente;
    private int capacidadVolumenM3;
    private int alturaM;
    private int capacidadCargaKg;

    public Camion(String patente, int capacidadVolumenM3, int alturaM, int capacidadCargaKg, Chofer chofer) {
        this.patente = patente;
        this.capacidadVolumenM3 = capacidadVolumenM3;
        this.alturaM = alturaM;
        this.capacidadCargaKg = capacidadCargaKg;
    }
}
