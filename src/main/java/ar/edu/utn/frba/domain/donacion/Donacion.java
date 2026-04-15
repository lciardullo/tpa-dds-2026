package ar.edu.utn.frba.domain.donacion;

import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

public class Donacion {
    @Setter
    private String descripcion;
    private List<> bienesDonados;

    public Donacion(){
        this.descripcion = null;
        this.bienesDonados = new ArrayList<>();
    }

    public void agregarBien(bienDonado ... bienDonado){}
}
