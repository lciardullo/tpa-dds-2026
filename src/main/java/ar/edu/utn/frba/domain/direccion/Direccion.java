package ar.edu.utn.frba.domain.direccion;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Direccion {
    private String calle;
    private String numero;
    private String ciudad;
    private String provincia;

    public Direccion(String calle, String numero){
        this.calle = calle;
        this.numero = numero;
        this.ciudad = null;
        this.provincia = null;
    }
}
