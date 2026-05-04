package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EntidadBeneficiaria {
    private String razonSocial;
    private Direccion direccion;
    private MedioContacto telefono;
    @Getter
    private List<MedioContacto> mails;
    @Getter
    private List<Necesidad> necesidades;

    public EntidadBeneficiaria(String razonSocial, Direccion direccion, MedioContacto telefono) {
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.telefono = telefono;

        this.mails = new ArrayList<>();
        this.necesidades = new ArrayList<>();
    }

    public void agregarEmails(MedioContacto ... mails) {
        Collections.addAll(this.mails, mails);
    }

    public void agregarNecesidades(Necesidad ... necesidades) {
        Collections.addAll(this.necesidades, necesidades);
    }

    public void confirmarRecepcion(BienDonado donacion, List<String> fotos) {
        // TODO
    }
}
