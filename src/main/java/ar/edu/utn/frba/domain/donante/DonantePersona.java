package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.Genero;

public class DonantePersona extends Donante {
    private String nombre;
    private String apellido;
    private int edad;
    private String numeroDocumento;
    private Genero genero;

    public DonantePersona(){
    }
}
