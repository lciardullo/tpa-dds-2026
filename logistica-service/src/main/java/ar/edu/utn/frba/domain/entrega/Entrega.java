package ar.edu.utn.frba.domain.entrega;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class Entrega {
    private Long id;
    private String idEntidadBeneficiaria;
    private String idDonacion;
    private Direccion direccion;
    private double pesoKg;
    private double volumenM3;
    private EstadoEntrega estado;
    private LocalDateTime fechaEntrega;
    private String motivoFallida;
    private boolean replanificable;

    public Entrega(Direccion direccion, double pesoKg, double volumenM3) {
        this.direccion = direccion;
        this.pesoKg = pesoKg;
        this.volumenM3 = volumenM3;
        this.estado = EstadoEntrega.PENDIENTE;
        this.replanificable = false;
    }
}
