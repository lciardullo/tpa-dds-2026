package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaUpdateRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static ar.edu.utn.frba.mappers.CommonDtoMapper.toDireccion;
import static ar.edu.utn.frba.mappers.CommonDtoMapper.toDireccionResponse;
import static ar.edu.utn.frba.mappers.CommonDtoMapper.toMedioContacto;
import static ar.edu.utn.frba.mappers.CommonDtoMapper.toMedioContactoResponse;

@Service
@Transactional
public class DonantePersonaServiceImp implements DonantePersonaService {

    private final DonantePersonaRepository donantePersonaRepository;
    private final DonanteRepository donanteRepository;
    private final IncentivosAdapter incentivosAdapter;

    public DonantePersonaServiceImp(
            DonantePersonaRepository donantePersonaRepository,
            DonanteRepository donanteRepository,
            IncentivosAdapter incentivosAdapter
    ) {
        this.donantePersonaRepository = donantePersonaRepository;
        this.donanteRepository = donanteRepository;
        this.incentivosAdapter = incentivosAdapter;
    }

    @Override
    public DonantePersonaResponse crearDonante(DonantePersonaCreateRequest request) {
        validarDni(request.dni(), null);
        DonantePersona donantePersona = new DonantePersona(request.nombre(), request.apellido(), request.edad(), request.dni(), request.genero());
        Donante donante = new Donante(donantePersona.getNombre(), toMedioContacto(request.email()), TipoDonante.PERSONA);
        donante.setDireccion(toDireccion(request.direccion()));
        donantePersona.setDonante(donante);
        donantePersonaRepository.save(donantePersona);
        donanteRepository.save(donante);
        sincronizarConIncentivos(donante);
        return toResponse(donantePersona);
    }

    @Override
    public DonantePersonaResponse findById(UUID id) {
        return toResponse(getDonanteOrThrow(id));
    }

    @Override
    public DonantePersonaResponse update(DonantePersonaUpdateRequest request) {
        validateUpdateRequest(request);
        DonantePersona donantePersona = getDonanteOrThrow(request.id());
        Donante donante = donantePersona.getDonante();

        if (request.nombre() != null && !request.nombre().isBlank()) {
            donantePersona.setNombre(request.nombre());
            donante.setNombre(request.nombre());
        }
        if (request.apellido() != null && !request.apellido().isBlank()) {
            donantePersona.setApellido(request.apellido());
        }
        if (request.edad() != null) {
            donantePersona.setEdad(request.edad());
        }
        if (request.dni() != null && !request.dni().isBlank()) {
            validarDni(request.dni(), request.id());
            donantePersona.setNumeroDocumento(request.dni());
        }
        if (request.genero() != null) {
            donantePersona.setGenero(request.genero());
        }
        if (request.direccion() != null) {
            donante.setDireccion(toDireccion(request.direccion()));
        }
        if (request.email() != null) {
            donante.elegirMedioPreferido(toMedioContacto(request.email()));
        }

        donanteRepository.save(donante);
        donantePersonaRepository.save(donantePersona);
        sincronizarConIncentivos(donante);
        return toResponse(donantePersona);
    }

    @Override
    public List<DonantePersonaResponse> findAll() {
        return donantePersonaRepository.findAll().stream().map(this::toResponse).toList();
    }

    private void validarDni(String valor, UUID idActual) {
        donantePersonaRepository.findByNumeroDocumento(DonantePersona.normalizarDni(valor)).stream()
                .filter(p -> !p.getDonante().getId().equals(idActual))
                .findAny().ifPresent(p -> { throw new BusinessException("Ya existe un donante con ese DNI."); });
    }

    @Override
    public void deleteById(UUID id) {
        DonantePersona donantePersona = getDonanteOrThrow(id);
        donantePersonaRepository.delete(donantePersona);
    }

    @Override
    public DonantePersonaResponse actualizarMedioPreferido(UUID id, MedioContactoRequest request) {
        if (request == null) {
            throw new BusinessException("El medio de contacto es obligatorio");
        }

        DonantePersona donantePersona = getDonanteOrThrow(id);
        Donante donante = donantePersona.getDonante();
        donante.elegirMedioPreferido(toMedioContacto(request));
        donanteRepository.save(donante);
        donantePersonaRepository.save(donantePersona);
        sincronizarConIncentivos(donante);
        return toResponse(donantePersona);
    }

    private DonantePersona getDonanteOrThrow(UUID donanteId) {
        return donantePersonaRepository.findByDonanteId(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donante persona con id " + donanteId));
    }

    public DonantePersonaResponse toResponse(DonantePersona donantePersona) {
        return new DonantePersonaResponse(
                donantePersona.getDonante().getId(),
                donantePersona.getDonante().getTipoDonante(),
                donantePersona.getNombre(),
                donantePersona.getApellido(),
                donantePersona.getEdad(),
                donantePersona.getNumeroDocumento(),
                toMedioContactoResponse(donantePersona.getDonante().getMedioPreferido()),
                toDireccionResponse(donantePersona.getDonante().getDireccion())
        );
    }

    private void validateUpdateRequest(DonantePersonaUpdateRequest request) {
        if (request == null) throw new BusinessException("El body del donante es obligatorio");
    }

    private void sincronizarConIncentivos(Donante donante) {
        incentivosAdapter.sincronizarDonante(
                donante.getId(),
                donante.getNombre(),
                "PERSONA_HUMANA",
                donante.getMedioPreferido()
        );
    }
}
