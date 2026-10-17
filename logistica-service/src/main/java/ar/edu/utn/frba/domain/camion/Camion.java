package ar.edu.utn.frba.domain.camion;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity("camiones")
@Getter
@Setter
@NoArgsConstructor
public class Camion {

    @Id
    private Long id;
    private String patente;
    private int capacidadVolumenM3;
    private int alturaM;
    private int capacidadCargaKg;
    private boolean activo;
    private String identificadorGps;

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
