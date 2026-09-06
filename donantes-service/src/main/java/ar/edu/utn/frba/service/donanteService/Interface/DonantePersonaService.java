package ar.edu.utn.frba.service.donanteService.Interface;

import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaUpdateRequest;

import java.util.List;
import java.util.UUID;

public interface DonantePersonaService {
    DonantePersonaResponse crearDonante(DonantePersonaCreateRequest donante);

    List<DonantePersonaResponse> findAll();

    DonantePersonaResponse findById(UUID id);


    DonantePersonaResponse update(DonantePersonaUpdateRequest request);

    void deleteById(UUID id);

    DonantePersonaResponse actualizarMedioPreferido(UUID id, MedioContactoRequest request);

}
