package ar.edu.utn.frba.domain.donante;

import lombok.Getter;

@Getter
public class Rubro {

    private String nombreRubro;

    public Rubro(String nombreRubro) {
        this.nombreRubro = nombreRubro;
    }
}
