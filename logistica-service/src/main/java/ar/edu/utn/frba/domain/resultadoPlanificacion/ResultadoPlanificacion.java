package ar.edu.utn.frba.domain.resultadoPlanificacion;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity("resultados_planificacion")
@Getter
@Setter
public class ResultadoPlanificacion {

    @Id
    private Long id;
    @Reference
    private List<RutaPlanificada> rutasPlanificadas;

    public ResultadoPlanificacion() {
        this.rutasPlanificadas = new ArrayList<>();
    }

    public void agregarRutaPlanificada(RutaPlanificada rutaPlanificada) {
        this.rutasPlanificadas.add(rutaPlanificada);
    }
}
