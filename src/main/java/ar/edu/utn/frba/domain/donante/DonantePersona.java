package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.Genero;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;

public class DonantePersona extends Donante {

    private String nombre;
    private String apellido;
    private int edad;
    private String numeroDocumento;
    private Genero genero;
    private Direccion direccion;
    private MedioContacto medioPreferido;

    public DonantePersona(Usuario usuario, String nombre, String apellido, int edad, String numeroDocumento, Genero genero, Direccion direccion, MedioContacto medioPreferido) {
        super(usuario);
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.numeroDocumento = numeroDocumento;
        this.genero = genero;
        this.direccion = direccion;
        this.medioPreferido = medioPreferido;
    }

    public void cambiarMedioPreferido(MedioContacto medioContacto) {
    }
}
