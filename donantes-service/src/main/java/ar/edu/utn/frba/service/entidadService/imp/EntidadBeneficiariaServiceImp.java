package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.mappers.CommonDtoMapper;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;

import java.util.List;

import static ar.edu.utn.frba.mappers.CommonDtoMapper.toDireccion;
import static ar.edu.utn.frba.mappers.CommonDtoMapper.toDireccionResponse;
import static ar.edu.utn.frba.mappers.CommonDtoMapper.toTelefono;
import static ar.edu.utn.frba.mappers.CommonDtoMapper.toTelefonoResponse;

@Service
public class EntidadBeneficiariaServiceImp implements EntidadBeneficiariaService {

    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;

    public EntidadBeneficiariaServiceImp(EntidadBeneficiariaRepository entidadBeneficiariaRepository) {
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    }

    @Override
    public EntidadBeneficiariaResponse crearEntidad(EntidadBeneficiariaCreateRequest request) {
        EntidadBeneficiaria entidadBeneficiaria = new EntidadBeneficiaria(
                request.razonSocial(),
                toDireccion(request.direccion()),
                toTelefono(request.telefono())
        );

        if (request.mails() != null) {
            request.mails().stream()
                    .map(CommonDtoMapper::toEmail)
                    .forEach(entidadBeneficiaria::agregarEmails);
        }

        entidadBeneficiariaRepository.save(entidadBeneficiaria);
        return toResponse(entidadBeneficiaria);
    }

    @Override
    public List<EntidadBeneficiariaResponse> findAll() {
        return entidadBeneficiariaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public EntidadBeneficiariaResponse findById(Long id) {
        return toResponse(getEntidadOrThrow(id));
    }

    @Override
    public EntidadBeneficiariaResponse update(EntidadBeneficiariaUpdateRequest request) {
        validateUpdateRequest(request);
        EntidadBeneficiaria entidadBeneficiaria = getEntidadOrThrow(request.id());

        entidadBeneficiariaRepository.save(entidadBeneficiaria);
        return toResponse(entidadBeneficiaria);
    }

    @Override
    public void deleteById(Long id) {
        EntidadBeneficiaria entidadBeneficiaria = getEntidadOrThrow(id);
        entidadBeneficiariaRepository.delete(entidadBeneficiaria);
    }

    private EntidadBeneficiaria getEntidadOrThrow(Long id) {
        return entidadBeneficiariaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro entidad beneficiaria con id " + id));
    }

    private EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria) {
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getRazonSocial(),
                toTelefonoResponse(entidadBeneficiaria.getTelefono()),
                entidadBeneficiaria.getMails().stream().map(CommonDtoMapper::toEmailResponse).toList(),
                toDireccionResponse(entidadBeneficiaria.getDireccion())
        );
    }

    private void validateUpdateRequest(EntidadBeneficiariaUpdateRequest request) {
        if (request == null) throw new BusinessException("El body de la entidad beneficiaria es obligatorio");
    }
}
