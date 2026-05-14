package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.dtos.donante.DonantePersonaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaUpdateRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaRepository;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DonantePersonaServiceImp implements DonantePersonaService {

    private final DonantePersonaRepository donantePersonaRepository;

    public DonantePersonaServiceImp(DonantePersonaRepository donantePersonaRepository){
        this.donantePersonaRepository = donantePersonaRepository;
    }

    @Override
    public DonantePersonaResponse crearDonante(DonantePersonaCreateRequest request) {
        DonantePersona donantePersona = new DonantePersona(request.nombre(), request.apellido(), request.edad(), request.dni(), request.genero());
        Donante donante = new Donante(request.email());
        donante.setDireccion(request.direccion());
        donantePersona.setDonante(donante);
        donantePersonaRepository.save(donantePersona);
        return toResponse(donantePersona);
    }

    @Override
    public DonantePersonaResponse findById(Long id) {
        return toResponse(getDonanteOrThrow(id));
    }

    @Override
    public DonantePersonaResponse update(DonantePersonaUpdateRequest request) {
        validateUpdateRequest(request);
        DonantePersona donantePersona = getDonanteOrThrow(request.id());

        donantePersonaRepository.save(donantePersona);
        return toResponse(donantePersona);
    }

    @Override
    public List<DonantePersonaResponse> findAll() {
        return donantePersonaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public void deleteById(Long id) {
        DonantePersona donantePersona = getDonanteOrThrow(id);
        donantePersonaRepository.delete(donantePersona);
    }

    private DonantePersona getDonanteOrThrow(Long donanteId) {
        return donantePersonaRepository.findById(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró producto con id " + donanteId));
    }

    public DonantePersonaResponse toResponse(DonantePersona donantePersona){
        return new DonantePersonaResponse(
                donantePersona.getNombre(),
                donantePersona.getApellido(),
                donantePersona.getEdad(),
                donantePersona.getNumeroDocumento(),
                donantePersona.getDonante().getMedioPreferido()
        );
    }

    private void validateUpdateRequest(DonantePersonaUpdateRequest request) {
        if (request == null) throw new BusinessException("El body del producto es obligatorio");
//        if (request.id() == null) throw new BusinessException("El id del producto es obligatorio");
//        if (request.comercioId() == null) throw new BusinessException("El comercioId es obligatorio");
//        if (request.tipoProductoId() == null) throw new BusinessException("El tipoProductoId es obligatorio");
    }
}
