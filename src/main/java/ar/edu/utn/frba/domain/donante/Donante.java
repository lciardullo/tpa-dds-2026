package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;

public class Donante {

    private TipoDonante tipoDonante;
    private MedioContacto medioPreferido;

    public Donante(TipoDonante tipoDonante, MedioContacto medioPreferido) {
        this.tipoDonante = tipoDonante;
        this.medioPreferido = medioPreferido;
    }
}
