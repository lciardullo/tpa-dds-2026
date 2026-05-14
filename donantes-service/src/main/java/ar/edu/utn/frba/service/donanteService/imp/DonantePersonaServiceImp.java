package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.dtos.donante.DireccionRequest;
import ar.edu.utn.frba.dtos.donante.DireccionResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaUpdateRequest;
import ar.edu.utn.frba.dtos.donante.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.MedioContactoResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaRepository;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonantePersonaServiceImp implements DonantePersonaService {

    private final DonantePersonaRepository donantePersonaRepository;

    public DonantePersonaServiceImp(DonantePersonaRepository donantePersonaRepository) {
        this.donantePersonaRepository = donantePersonaRepository;
    }

    @Override
    public DonantePersonaResponse crearDonante(DonantePersonaCreateRequest request) {
        DonantePersona donantePersona = new DonantePersona(request.nombre(), request.apellido(), request.edad(), request.dni(), request.genero());
        Donante donante = new Donante(toMedioContacto(request.email()));
        donante.setDireccion(toDireccion(request.direccion()));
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
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donante persona con id " + donanteId));
    }

    public DonantePersonaResponse toResponse(DonantePersona donantePersona) {
        return new DonantePersonaResponse(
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

    private Direccion toDireccion(DireccionRequest request) {
        if (request == null) {
            return null;
        }
        return new Direccion(request.calle(), request.numero(), request.ciudad(), request.provincia());
    }

    private DireccionResponse toDireccionResponse(Direccion direccion) {
        if (direccion == null) {
            return null;
        }
        return new DireccionResponse(
                direccion.getCalle(),
                direccion.getNumero(),
                direccion.getCiudad(),
                direccion.getProvincia()
        );
    }

    private MedioContacto toMedioContacto(MedioContactoRequest request) {
        if (request == null) {
            return null;
        }
        return new MedioContacto(request.tipo(), request.valor());
    }

    private MedioContactoResponse toMedioContactoResponse(MedioContacto medioContacto) {
        if (medioContacto == null) {
            return null;
        }
        return new MedioContactoResponse(medioContacto.getTipo(), medioContacto.getValor());
    }
}
