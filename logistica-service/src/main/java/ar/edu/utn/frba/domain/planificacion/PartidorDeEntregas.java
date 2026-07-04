package ar.edu.utn.frba.domain.planificacion;

import ar.edu.utn.frba.domain.entrega.Entrega;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PartidorDeEntregas {

    public List<List<Entrega>> partir(List<Entrega> entregas, int tamanioLote) {
        List<List<Entrega>> lotes = new ArrayList<>();

        for (int inicio = 0; inicio < entregas.size(); inicio += tamanioLote) {
            int fin = Math.min(inicio + tamanioLote, entregas.size());
            lotes.add(entregas.subList(inicio, fin));
        }

        return lotes;
    }
}
