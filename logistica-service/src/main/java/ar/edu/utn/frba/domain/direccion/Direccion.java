package ar.edu.utn.frba.domain.direccion;

import lombok.Getter;

@Getter
public class Direccion {

    private String calle;
    private String numero;
    private String ciudad;
    private String provincia;

    public Direccion(String calle, String numero, String ciudad, String provincia) {
        this.calle = calle;
        this.numero = numero;
        this.ciudad = ciudad;
        this.provincia = provincia;
    }
}
