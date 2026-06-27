package ar.edu.utn.frba.domain.entrega;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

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
    private EstadoEntrega estadoEntrega;
    private List<String> fotosUrl;
    private LocalDateTime fechaEntrega;
    private String motivoNoRecibida;


    public void confirmarEntrega(List<String> fotos) {
        this.fotosUrl = fotos;
        this.fechaEntrega = LocalDateTime.now();
    }

    public void marcarNoRecibida(String motivo) {
        this.motivoNoRecibida = motivo;
    }

}

