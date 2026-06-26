package ar.edu.utn.frba.service.callback;

import ar.edu.utn.frba.dtos.planRoute.PlanificadorCallbackRecord;
import ar.edu.utn.frba.dtos.planRoute.PlanningResultDto;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InMemoryPlanificadorCallbackService implements PlanificadorCallbackService {

    private final List<PlanificadorCallbackRecord> resultadosRecibidos = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public PlanificadorCallbackRecord registrarResultado(PlanningResultDto resultado) {
        if (resultado == null) {
            throw new BusinessException("El resultado de planificacion es obligatorio");
        }

        PlanificadorCallbackRecord record = new PlanificadorCallbackRecord(
                generadorId.siguiente(),
                LocalDateTime.now(),
                resultado
        );

        resultadosRecibidos.add(record);
        return record;
    }

    @Override
    public List<PlanificadorCallbackRecord> listarResultadosRecibidos() {
        return new ArrayList<>(resultadosRecibidos);
    }
}
