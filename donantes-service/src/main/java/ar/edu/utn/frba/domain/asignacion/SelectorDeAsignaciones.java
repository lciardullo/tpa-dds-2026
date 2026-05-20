package ar.edu.utn.frba.domain.asignacion;

import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;

import java.util.List;

public class SelectorDeAsignaciones {
    List<AlgoritmoDeAsignacion> algoritmosDeAsignacion;

    SelectorDeAsignaciones (List<AlgoritmoDeAsignacion> algoritmos){
        this.algoritmosDeAsignacion= algoritmos;
    }

    public List<EntidadBeneficiaria> buscarCandidatos(DonacionSegmentada donacion, List<EntidadBeneficiaria> todasLasEntidades) {

    //TODO
       return null;
    }

}

