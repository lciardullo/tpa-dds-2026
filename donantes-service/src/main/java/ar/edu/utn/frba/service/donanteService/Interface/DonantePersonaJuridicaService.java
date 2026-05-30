package ar.edu.utn.frba.service.donanteService.Interface;

import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaUpdateRequest;

import java.util.List;

public interface DonantePersonaJuridicaService {
    DonantePersonaJuridicaResponse crearDonante(DonantePersonaJuridicaCreateRequest donante);

    List<DonantePersonaJuridicaResponse> findAll();

    DonantePersonaJuridicaResponse findById(Long id);

    DonantePersonaJuridicaResponse update(DonantePersonaJuridicaUpdateRequest request);

    void deleteById(Long id);

    DonantePersonaJuridicaResponse actualizarMedioPreferido(Long id, MedioContactoRequest request);
}
