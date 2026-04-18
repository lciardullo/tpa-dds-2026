package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.Genero;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;

import java.util.List;

public class DonantePersona {

    private String nombre;
    private String apellido;
    private int edad;
    private String numeroDocumento;
    private Genero genero;
    private Direccion direccion;
    private MedioContacto medioPreferido;
    private Usuario usuario;
    private List<MedioContacto> mediosContacto;

    public DonantePersona(String nombre, String apellido, int edad, String numeroDocumento, Genero genero, Direccion direccion, MedioContacto medioPreferido, Usuario usuario, List<MedioContacto> mediosContacto) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.numeroDocumento = numeroDocumento;
        this.genero = genero;
        this.direccion = direccion;
        this.medioPreferido = medioPreferido;
        this.usuario = usuario;
        this.mediosContacto = mediosContacto;
    }
}
