package ar.edu.utn.frba.service.entidadService.Interface;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;

import java.util.List;

public interface EntidadBeneficiariaService {
    EntidadBeneficiariaResponse crearEntidad(EntidadBeneficiariaCreateRequest entidadBeneficiaria);

    List<EntidadBeneficiariaResponse> findAll();

    EntidadBeneficiariaResponse findById(Long id);

    MedioContactoResponse findMediosContactoById(Long id);

    EntidadBeneficiariaResponse update(EntidadBeneficiariaUpdateRequest request);

    EntidadBeneficiariaResponse asignarDonacion(Long entidadBeneficiariaId, Long donacionSegmentadaId);

    EntidadBeneficiariaResponse asignarDonacion(Long entidadBeneficiariaId, Long donacionSegmentadaId, Long necesidadId);

    EntidadBeneficiaria getEntidadOrThrow(Long id);

    EntidadBeneficiariaResponse save(EntidadBeneficiaria entidadBeneficiaria);

    void deleteById(Long id);
    boolean eliminarNecesidad(Long entidadId, Long necesidadId);
}
