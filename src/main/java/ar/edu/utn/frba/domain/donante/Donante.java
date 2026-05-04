package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Donante {

    private String id;
    private TipoDonante tipoDonante;

    private MedioContacto medioPreferido;
    private List<MedioContacto> mediosContacto = new ArrayList<>();

    private Usuario usuario;
    private Direccion direccion;

    private DonantePersona donantePersona;
    private DonantePersonaJuridica donantePersonaJuridica;

    public Donante(TipoDonante tipoDonante, MedioContacto email) {
        if (email == null || email.getTipo() != TipoMedio.EMAIL) {
            throw new IllegalArgumentException("El donante debe tener un email obligatorio");
        }

        this.tipoDonante = tipoDonante;
        this.mediosContacto.add(email);
        this.medioPreferido = email;
    }

    public static Donante crearPersona(DonantePersona datosPersona, MedioContacto email) {
        Donante donante = new Donante(TipoDonante.PERSONA, email);
        donante.donantePersona = datosPersona;
        return donante;
    }

    public static Donante crearJuridica(DonantePersonaJuridica datosJuridicos, MedioContacto email) {
        Donante donante = new Donante(TipoDonante.JURIDICA, email);
        donante.donantePersonaJuridica = datosJuridicos;
        return donante;
    }

    public void elegirMedioPreferido(MedioContacto tipoMedio) {
        this.medioPreferido = tipoMedio;
    }

    public void agregarMedioContacto(MedioContacto medio) {
        this.mediosContacto.add(medio);
    }

    public void cambiarDireccion(Direccion nuevaDireccion) {
        this.direccion = nuevaDireccion;
    }
}
