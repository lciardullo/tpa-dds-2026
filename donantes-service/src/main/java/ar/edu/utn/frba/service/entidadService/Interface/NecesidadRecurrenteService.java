package ar.edu.utn.frba.service.entidadService.Interface;

import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteUpdateRequest;

import java.util.List;

public interface NecesidadRecurrenteService {
    NecesidadRecurrenteResponse crearNecesidadRecurrente(NecesidadRecurrenteCreateRequest necesidadRecurrente);

    List<NecesidadRecurrenteResponse> findAll();

    NecesidadRecurrenteResponse findById(Long id);

    NecesidadRecurrenteResponse update(NecesidadRecurrenteUpdateRequest request);

    void deleteById(Long id);
}
