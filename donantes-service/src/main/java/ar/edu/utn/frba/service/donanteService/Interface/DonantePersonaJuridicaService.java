package ar.edu.utn.frba.service.donanteService.Interface;

import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaUpdateRequest;

import java.util.List;
import java.util.UUID;

public interface DonantePersonaJuridicaService {
    DonantePersonaJuridicaResponse crearDonante(DonantePersonaJuridicaCreateRequest donante);

    List<DonantePersonaJuridicaResponse> findAll();

    DonantePersonaJuridicaResponse findById(UUID id);

    DonantePersonaJuridicaResponse update(DonantePersonaJuridicaUpdateRequest request);

    void deleteById(UUID id);

    DonantePersonaJuridicaResponse actualizarMedioPreferido(UUID id, MedioContactoRequest request);
}
