package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.Genero;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class DonantePersona {

    private String nombre;
    private String apellido;
    private Date edad;
    private String numeroDocumento;
    private Genero genero;
    private Donante donante;

    public DonantePersona(
            String nombre,
            String apellido,
            Date edad,
            String numeroDocumento,
            Genero genero
    ) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.numeroDocumento = numeroDocumento;
        this.genero = genero;
    }
}
