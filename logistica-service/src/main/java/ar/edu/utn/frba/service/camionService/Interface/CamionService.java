package ar.edu.utn.frba.service.camionService.Interface;

import ar.edu.utn.frba.dtos.camion.CamionCreateRequest;
import ar.edu.utn.frba.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dtos.camion.CamionUpdateRequest;

import java.util.List;

public interface CamionService {

    List<CamionResponse> findAll();

    CamionResponse findById(Long id);

    CamionResponse create(CamionCreateRequest request);

    CamionResponse update(CamionUpdateRequest request);

    CamionResponse vincularGps(Long id, String identificadorGps);

    CamionResponse darDeBaja(Long id);

    void deleteById(Long id);
}
