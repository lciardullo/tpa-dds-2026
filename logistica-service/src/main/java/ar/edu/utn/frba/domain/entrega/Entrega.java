package ar.edu.utn.frba.domain.entrega;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Entrega {

    private Direccion direccion;
    private EntidadBeneficiaria entidadBeneficiaria;
    private Donacion donacion;
}
