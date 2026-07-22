package ar.edu.utn.frba.domain.entidadBeneficiaria;

import ar.edu.utn.frba.domain.direccion.Direccion;
import lombok.Getter;

@Getter
public class EntidadBeneficiaria {

    private String razonSocial;
    private Direccion direccion;

    public EntidadBeneficiaria(String razonSocial, Direccion direccion) {
        this.razonSocial = razonSocial;
        this.direccion = direccion;
    }
}
