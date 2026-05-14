package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import ar.edu.utn.frba.domain.donante.Representante;
import ar.edu.utn.frba.domain.donante.Rubro;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.dtos.donante.DireccionRequest;
import ar.edu.utn.frba.dtos.donante.DireccionResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.dtos.donante.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.MedioContactoResponse;
import ar.edu.utn.frba.dtos.donante.RepresentanteRequest;
import ar.edu.utn.frba.dtos.donante.RepresentanteResponse;
import ar.edu.utn.frba.dtos.donante.RubroRequest;
import ar.edu.utn.frba.dtos.donante.RubroResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaJuridicaRepository;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaJuridicaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonantePersonaJuridicaServiceImp implements DonantePersonaJuridicaService {

    private final DonantePersonaJuridicaRepository donantePersonaJuridicaRepository;

    public DonantePersonaJuridicaServiceImp(DonantePersonaJuridicaRepository donantePersonaJuridicaRepository) {
        this.donantePersonaJuridicaRepository = donantePersonaJuridicaRepository;
    }

    @Override
    public DonantePersonaJuridicaResponse crearDonante(DonantePersonaJuridicaCreateRequest request) {
        DonantePersonaJuridica donantePersonaJuridica = new DonantePersonaJuridica(request.tipo(), request.razonSocial());
        donantePersonaJuridica.setRubro(toRubro(request.rubro()));
        if (request.representantes() != null) {
            request.representantes().stream()
                    .map(this::toRepresentante)
                    .forEach(donantePersonaJuridica::agregarRepresentante);
        }

        Donante donante = new Donante(toMedioContacto(request.email()));
        donante.setDireccion(toDireccion(request.direccion()));
        donantePersonaJuridica.setDonante(donante);
        donantePersonaJuridicaRepository.save(donantePersonaJuridica);
        return toResponse(donantePersonaJuridica);
    }

    @Override
    public DonantePersonaJuridicaResponse findById(Long id) {
        return toResponse(getDonanteOrThrow(id));
    }

    @Override
    public DonantePersonaJuridicaResponse update(DonantePersonaJuridicaUpdateRequest request) {
        validateUpdateRequest(request);
        DonantePersonaJuridica donantePersonaJuridica = getDonanteOrThrow(request.id());

        donantePersonaJuridicaRepository.save(donantePersonaJuridica);
        return toResponse(donantePersonaJuridica);
    }

    @Override
    public List<DonantePersonaJuridicaResponse> findAll() {
        return donantePersonaJuridicaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public void deleteById(Long id) {
        DonantePersonaJuridica donantePersonaJuridica = getDonanteOrThrow(id);
        donantePersonaJuridicaRepository.delete(donantePersonaJuridica);
    }

    private DonantePersonaJuridica getDonanteOrThrow(Long donanteId) {
        return donantePersonaJuridicaRepository.findById(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donante persona juridica con id " + donanteId));
    }

    public DonantePersonaJuridicaResponse toResponse(DonantePersonaJuridica donantePersonaJuridica) {
        return new DonantePersonaJuridicaResponse(
                donantePersonaJuridica.getRazonSocial(),
                donantePersonaJuridica.getTipo(),
                toRubroResponse(donantePersonaJuridica.getRubro()),
                donantePersonaJuridica.getRepresentantes().stream().map(this::toRepresentanteResponse).toList(),
                toMedioContactoResponse(donantePersonaJuridica.getDonante().getMedioPreferido()),
                toDireccionResponse(donantePersonaJuridica.getDonante().getDireccion())
        );
    }

    private void validateUpdateRequest(DonantePersonaJuridicaUpdateRequest request) {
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

    private Rubro toRubro(RubroRequest request) {
        if (request == null) {
            return null;
        }
        return new Rubro(request.nombreRubro());
    }

    private RubroResponse toRubroResponse(Rubro rubro) {
        if (rubro == null) {
            return null;
        }
        return new RubroResponse(rubro.getNombreRubro());
    }

    private Representante toRepresentante(RepresentanteRequest request) {
        return new Representante(request.nombre());
    }

    private RepresentanteResponse toRepresentanteResponse(Representante representante) {
        return new RepresentanteResponse(representante.getNombre());
    }
}
