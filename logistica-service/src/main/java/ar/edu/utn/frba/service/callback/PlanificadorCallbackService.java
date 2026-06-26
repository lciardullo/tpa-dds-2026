package ar.edu.utn.frba.service.callback;

import ar.edu.utn.frba.dtos.planRoute.PlanificadorCallbackRecord;
import ar.edu.utn.frba.dtos.planRoute.PlanningResultDto;

import java.util.List;

public interface PlanificadorCallbackService {

    PlanificadorCallbackRecord registrarResultado(PlanningResultDto resultado);

    List<PlanificadorCallbackRecord> listarResultadosRecibidos();
}
