package ar.edu.utn.frba.domain.adapter;

import lombok.Getter;

import java.util.List;

@Getter
public class DatosRutasPlanificadas {

    private final List<RutaPlanificadaDatos> rutas;

    public DatosRutasPlanificadas(List<RutaPlanificadaDatos> rutas) {
        this.rutas = rutas == null ? List.of() : List.copyOf(rutas);
    }
}
