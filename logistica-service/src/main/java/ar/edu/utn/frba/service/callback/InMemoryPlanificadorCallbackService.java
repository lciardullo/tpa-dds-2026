package ar.edu.utn.frba.service.callback;

import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class InMemoryPlanificadorCallbackService implements PlanificadorCallbackService {

    private final List<ResultadoPlanificacion> resultadosRecibidos = new ArrayList<>();

    @Override
    public ResultadoPlanificacion registrarResultado(ResultadoPlanificacion resultado) {
        if (resultado == null) {
            throw new BusinessException("El resultado de planificacion es obligatorio");
        }

        resultadosRecibidos.add(resultado);
        return resultado;
    }

    @Override
    public List<ResultadoPlanificacion> listarResultadosRecibidos() {
        return new ArrayList<>(resultadosRecibidos);
    }
}
