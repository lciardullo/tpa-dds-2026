package ar.edu.utn.frba.service.callback;

import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.config.MongoSequenceService;
import ar.edu.utn.frba.exceptions.BusinessException;
import dev.morphia.Datastore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InMemoryPlanificadorCallbackService implements PlanificadorCallbackService {

    private final Datastore datastore;
    private final MongoSequenceService sequenceService;

    @Override
    public ResultadoPlanificacion registrarResultado(ResultadoPlanificacion resultado) {
        if (resultado == null) {
            throw new BusinessException("El resultado de planificacion es obligatorio");
        }

        if (resultado.getId() == null) {
            resultado.setId(sequenceService.next("resultados_planificacion"));
        }
        datastore.save(resultado);
        return resultado;
    }

    @Override
    public List<ResultadoPlanificacion> listarResultadosRecibidos() {
        return datastore.find(ResultadoPlanificacion.class).iterator().toList();
    }
}
