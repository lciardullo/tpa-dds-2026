package ar.edu.utn.frba.domain.donacion;

import ar.edu.utn.frba.domain.bien.BienDonado;

import java.util.ArrayList;
import java.util.List;

public class Donacion {

    private String descripcion;
    private List<BienDonado> bienesDonados;

    public Donacion(String descripcion) {
        this.descripcion = descripcion;
        this.bienesDonados = new ArrayList<>();
    }

    public void agregarBien(BienDonado bienDonado) {
    }
}
