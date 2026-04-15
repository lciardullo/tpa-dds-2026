package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;

import java.util.ArrayList;
import java.util.List;

public class Necesidad {

    private List<SubCategoria> bienes;
    private String descripcion;
    private Boolean esExtraordinaria;

    public Necesidad(String descripcion, Boolean esExtraordinaria) {
        this.bienes = new ArrayList<>();
        this.descripcion = descripcion;
        this.esExtraordinaria = esExtraordinaria;
    }
}
