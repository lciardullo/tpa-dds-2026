package ar.edu.utn.frba.domain.direccion;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class Direccion {

    private String calle;
    private String numero;
    private String ciudad;
    private String provincia;
    private double latitud;
    private double longitud;


    public Direccion(String calle, String numero, String ciudad, String provincia, double latitud, double longitud) {
        this.calle = calle;
        this.numero = numero;
        this.ciudad = ciudad;
        this.provincia = provincia;
        this.latitud = latitud;
        this.longitud = longitud;
    }
}
