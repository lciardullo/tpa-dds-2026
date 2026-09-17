package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import ar.edu.utn.frba.domain.donante.Representante;
import ar.edu.utn.frba.domain.donante.Rubro;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaCreateRequest;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaResponse;
import ar.edu.utn.frba.dtos.donante.DonantePersonaJuridicaUpdateRequest;
import ar.edu.utn.frba.dtos.donante.RepresentanteRequest;
import ar.edu.utn.frba.dtos.donante.RepresentanteResponse;
import ar.edu.utn.frba.dtos.donante.RubroResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaJuridicaRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.donante.Interface.RubroRepository;
import ar.edu.utn.frba.service.donanteService.Interface.DonantePersonaJuridicaService;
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
public class DonantePersonaJuridicaServiceImp implements DonantePersonaJuridicaService {

    private final DonantePersonaJuridicaRepository donantePersonaJuridicaRepository;
    private final DonanteRepository donanteRepository;
    private final RubroRepository rubroRepository;
    private final IncentivosAdapter incentivosAdapter;

    public DonantePersonaJuridicaServiceImp(
            DonantePersonaJuridicaRepository donantePersonaJuridicaRepository,
            DonanteRepository donanteRepository,
            RubroRepository rubroRepository,
            IncentivosAdapter incentivosAdapter
    ) {
        this.donantePersonaJuridicaRepository = donantePersonaJuridicaRepository;
        this.donanteRepository = donanteRepository;
        this.rubroRepository = rubroRepository;
        this.incentivosAdapter = incentivosAdapter;
    }

    @Override
    public DonantePersonaJuridicaResponse crearDonante(DonantePersonaJuridicaCreateRequest request) {
        DonantePersonaJuridica donantePersonaJuridica = new DonantePersonaJuridica(request.tipo(), request.razonSocial());
        donantePersonaJuridica.setRubro(getRubroOrThrow(request.rubroId()));
        if (request.representantes() != null) {
            request.representantes().stream()
                    .map(this::toRepresentante)
                    .forEach(donantePersonaJuridica::agregarRepresentante);
        }

        Donante donante = new Donante(donantePersonaJuridica.getRazonSocial(), toMedioContacto(request.email()), TipoDonante.JURIDICA);
        donante.setDireccion(toDireccion(request.direccion()));
        donantePersonaJuridica.setDonante(donante);
        donantePersonaJuridicaRepository.save(donantePersonaJuridica);
        donanteRepository.save(donante);
        sincronizarConIncentivos(donante);
        return toResponse(donantePersonaJuridica);
    }

    @Override
    public DonantePersonaJuridicaResponse findById(UUID id) {
        return toResponse(getDonanteOrThrow(id));
    }

    @Override
    public DonantePersonaJuridicaResponse update(DonantePersonaJuridicaUpdateRequest request) {
        validateUpdateRequest(request);
        DonantePersonaJuridica donantePersonaJuridica = getDonanteOrThrow(request.id());
        Donante donante = donantePersonaJuridica.getDonante();

        if (request.razonSocial() != null && !request.razonSocial().isBlank()) {
            donantePersonaJuridica.setRazonSocial(request.razonSocial());
            donante.setNombre(request.razonSocial());
        }
        if (request.tipo() != null) {
            donantePersonaJuridica.setTipo(request.tipo());
        }
        if (request.rubroId() != null) {
            donantePersonaJuridica.setRubro(getRubroOrThrow(request.rubroId()));
        }
        if (request.representantes() != null) {
            donantePersonaJuridica.getRepresentantes().clear();
            request.representantes().stream()
                    .map(this::toRepresentante)
                    .forEach(donantePersonaJuridica::agregarRepresentante);
        }
        if (request.direccion() != null) {
            donante.setDireccion(toDireccion(request.direccion()));
        }
        if (request.email() != null) {
            donante.elegirMedioPreferido(toMedioContacto(request.email()));
        }

        donanteRepository.save(donante);
        donantePersonaJuridicaRepository.save(donantePersonaJuridica);
        sincronizarConIncentivos(donante);
        return toResponse(donantePersonaJuridica);
    }

    @Override
    public List<DonantePersonaJuridicaResponse> findAll() {
        return donantePersonaJuridicaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public void deleteById(UUID id) {
        DonantePersonaJuridica donantePersonaJuridica = getDonanteOrThrow(id);
        donantePersonaJuridicaRepository.delete(donantePersonaJuridica);
    }

    @Override
    public DonantePersonaJuridicaResponse actualizarMedioPreferido(UUID id, MedioContactoRequest request) {
        if (request == null) {
            throw new BusinessException("El medio de contacto es obligatorio");
        }

        DonantePersonaJuridica donantePersonaJuridica = getDonanteOrThrow(id);
        Donante donante = donantePersonaJuridica.getDonante();
        donante.elegirMedioPreferido(toMedioContacto(request));
        donanteRepository.save(donante);
        donantePersonaJuridicaRepository.save(donantePersonaJuridica);
        sincronizarConIncentivos(donante);
        return toResponse(donantePersonaJuridica);
    }

    private DonantePersonaJuridica getDonanteOrThrow(UUID donanteId) {
        return donantePersonaJuridicaRepository.findByDonanteId(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donante persona juridica con id " + donanteId));
    }

    public DonantePersonaJuridicaResponse toResponse(DonantePersonaJuridica donantePersonaJuridica) {
        return new DonantePersonaJuridicaResponse(
                donantePersonaJuridica.getDonante().getId(),
                donantePersonaJuridica.getDonante().getTipoDonante(),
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

    private Rubro getRubroOrThrow(Long rubroId) {
        if (rubroId == null) {
            throw new BusinessException("El rubro es obligatorio");
        }
        return rubroRepository.findById(rubroId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el rubro con id " + rubroId));
    }

    private RubroResponse toRubroResponse(Rubro rubro) {
        if (rubro == null) {
            return null;
        }
        return new RubroResponse(rubro.getId(), rubro.getNombreRubro());
    }

    private Representante toRepresentante(RepresentanteRequest request) {
        return new Representante(request.nombre());
    }

    private RepresentanteResponse toRepresentanteResponse(Representante representante) {
        return new RepresentanteResponse(representante.getNombre());
    }

    private void sincronizarConIncentivos(Donante donante) {
        incentivosAdapter.sincronizarDonante(
                donante.getId(),
                donante.getNombre(),
                "PERSONA_JURIDICA",
                donante.getMedioPreferido()
        );
    }
}
