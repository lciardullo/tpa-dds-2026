package ar.edu.utn.frba.service.entidadService.Interface;

import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaUpdateRequest;

import java.util.List;

public interface NecesidadExtraordinariaService {
    NecesidadExtraordinariaResponse crearNecesidadExtraordinaria(NecesidadExtraordinariaCreateRequest necesidadExtraordinaria);

    List<NecesidadExtraordinariaResponse> findAll();

    NecesidadExtraordinariaResponse findById(Long id);

    NecesidadExtraordinariaResponse update(NecesidadExtraordinariaUpdateRequest request);

    void deleteById(Long id);
}
