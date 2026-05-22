package ar.edu.utn.frba.domain.insignia;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Insignia {

    private Long id;
    private String nombre;
    private String descripcion;
    private String imagenBaseUrl;
}
