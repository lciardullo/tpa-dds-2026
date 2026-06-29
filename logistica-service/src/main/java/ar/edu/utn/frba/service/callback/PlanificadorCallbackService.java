package ar.edu.utn.frba.service.callback;

import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;

import java.util.List;

public interface PlanificadorCallbackService {

    ResultadoPlanificacion registrarResultado(ResultadoPlanificacion resultado);

    List<ResultadoPlanificacion> listarResultadosRecibidos();
}
