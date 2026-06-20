package ar.edu.utn.frba.domain.entrega;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.entidadBeneficiaria.EntidadBeneficiaria;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class Entrega {
    private Long id;
    private Direccion direccion;
    private EntidadBeneficiaria entidadBeneficiaria;
    private Donacion donacion;
    private double pesoKg;
    private double volumenM3;

    public Entrega(Long id, Direccion direccion, EntidadBeneficiaria entidadBeneficiaria, Donacion donacion) {
        this.id = id;
        this.direccion = direccion;
        this.entidadBeneficiaria = entidadBeneficiaria;
        this.donacion = donacion;
    }
}
