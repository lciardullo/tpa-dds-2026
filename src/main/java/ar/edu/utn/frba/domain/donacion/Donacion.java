package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.bien.BienDonado;

import java.util.List;

public class Donacion {

    private String descripcion;
    private List<BienDonado> bienesDonados;

    public Donacion(String descripcion, List<BienDonado> bienesDonados) {
        this.descripcion = descripcion;
        this.bienesDonados = bienesDonados;
    }

    public void agregarBien(BienDonado bienDonado) {
    }
}
