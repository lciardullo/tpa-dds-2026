package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.medioContacto.Email;
import ar.edu.utn.frba.domain.medioContacto.Telefono;

import java.util.ArrayList;
import java.util.List;

public class EntidadBeneficiaria {

    private String razonSocial;
    private Direccion direccion;
    private Telefono telefono;
    private List<Email> mails;

    public EntidadBeneficiaria(String razonSocial, Direccion direccion, Telefono telefono) {
        this.razonSocial = razonSocial;
        this.direccion = direccion;
        this.telefono = telefono;
        this.mails = new ArrayList<>();
    }

    public void registrarNecesidad(Necesidad necesidad) {
    }
}
