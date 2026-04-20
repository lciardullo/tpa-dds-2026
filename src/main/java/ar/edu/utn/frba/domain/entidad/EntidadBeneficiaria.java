package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.medioContacto.Email;
import ar.edu.utn.frba.domain.medioContacto.Telefono;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EntidadBeneficiaria {
    private String razonSocial;
    private Direccion direccion;
    private Telefono telefono;
    private List<Email> mails;
    private List<Necesidad> necesidades;

    public EntidadBeneficiaria(String razonSocial, Direccion direccion, Telefono telefono, List<Email> mails) {
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.mails = mails;

        this.necesidades = new ArrayList<>();
    }

    public void agregarNecesidades(Necesidad ... necesidades) {
        Collections.addAll(this.necesidades, necesidades);
    }

    public void confirmarRecepcion(BienDonado donacion, List<String> fotos) {
        // TODO
    }
}
