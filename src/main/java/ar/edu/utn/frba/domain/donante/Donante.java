package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Donante {
    private Usuario usuario;
    private List<MedioContacto> MediosContactos;
    private List<Donacion> donaciones;

    public Donante(Usuario usuario){
        this.usuario = usuario;
        this.MediosContactos = new ArrayList<>();
        this.donaciones = new ArrayList<>();
    }

    public void agregarDonacion(Donacion ... donaciones){
        Collections.addAll(this.donaciones, donaciones);
    }

}
