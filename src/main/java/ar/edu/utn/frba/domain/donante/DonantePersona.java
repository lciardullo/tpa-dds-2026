package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.Genero;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

//<<<<<<< HEAD
@Getter
//public class DonantePersona extends Donante {
//=======
public class DonantePersona implements Donante {
//>>>>>>> origin/requerimiento-4

    private String nombre;
    private String apellido;
    private int edad;
    private String numeroDocumento;
    private Genero genero;
    private Direccion direccion;
    private Usuario usuario;
//<<<<<<< HEAD
//=======
    private List<MedioContacto> mediosContacto;
    private TipoDonante tipoDonante;
//>>>>>>> origin/requerimiento-4

    private List<MedioContacto> mediosContacto = new ArrayList<>();

    public DonantePersona(
            String nombre,
            String apellido,
            int edad,
            String numeroDocumento,
            Genero genero,
            Direccion direccion,
            Usuario usuario,
            MedioContacto medioPreferido
    ) {
        super(ar.edu.utn.frba.domain.enumeracion.TipoDonante.PERSONA, medioPreferido);

        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.numeroDocumento = numeroDocumento;
        this.genero = genero;
        this.direccion = direccion;
        this.usuario = usuario;
    }

    public void agregarMedioContacto(MedioContacto medio) {
        this.mediosContacto.add(medio);
    }

    public void cambiarDireccion(Direccion nuevaDireccion) {
        this.direccion = nuevaDireccion;
    }
}