package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;

import java.util.List;

public class Necesidad {

    private List<SubCategoria> bienes;
    private String descripcion;
    private Boolean esExtraordinaria;

    public Necesidad(List<SubCategoria> bienes, String descripcion, Boolean esExtraordinaria) {
        this.bienes = bienes;
        this.descripcion = descripcion;
        this.esExtraordinaria = esExtraordinaria;
    }
}
