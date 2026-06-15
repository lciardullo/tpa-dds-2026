package ar.edu.utn.frba.service.entregaService.imp;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.entrega.DonacionResponse;
import ar.edu.utn.frba.dtos.entrega.EntregaRequest;
import ar.edu.utn.frba.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dtos.entrega.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.service.entregaService.Interface.EntregaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregaServiceImp implements EntregaService {

    private final EntregaRepository entregaRepository;

    public EntregaServiceImp(EntregaRepository entregaRepository) {
        this.entregaRepository = entregaRepository;
    }

    @Override
    public List<EntregaResponse> findAll() {
        return entregaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public EntregaResponse findById(Long id) {
        return toResponse(getEntregaOrThrow(id));
    }

    @Override
    public EntregaResponse create(EntregaRequest request) {
        validateRequest(request);
        Entrega entrega = toEntrega(request);
        return toResponse(entregaRepository.save(entrega));
    }

    @Override
    public EntregaResponse update(Long id, EntregaRequest request) {
        validateRequest(request);
        Entrega entrega = getEntregaOrThrow(id);
        entrega.setDireccion(toDireccion(request.direccion()));
        entrega.setEntidadBeneficiaria(new EntidadBeneficiaria(
                request.entidadBeneficiaria().razonSocial(),
                toDireccion(request.entidadBeneficiaria().direccion())
        ));
        entrega.setDonacion(new Donacion(request.donacion().id(), request.donacion().descripcion()));
        return toResponse(entregaRepository.save(entrega));
    }

    @Override
    public void deleteById(Long id) {
        Entrega entrega = getEntregaOrThrow(id);
        entregaRepository.delete(entrega);
    }

    private Entrega getEntregaOrThrow(Long id) {
        return entregaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro entrega con id " + id));
    }

    private Entrega toEntrega(EntregaRequest request) {
        return new Entrega(
                null,
                toDireccion(request.direccion()),
                new EntidadBeneficiaria(
                        request.entidadBeneficiaria().razonSocial(),
                        toDireccion(request.entidadBeneficiaria().direccion())
                ),
                new Donacion(request.donacion().id(), request.donacion().descripcion())
        );
    }

    private Direccion toDireccion(DireccionRequest request) {
        return new Direccion(
                request.calle(),
                request.numero(),
                request.ciudad(),
                request.provincia()
        );
    }

    private EntregaResponse toResponse(Entrega entrega) {
        return new EntregaResponse(
                entrega.getId(),
                new DireccionResponse(
                        entrega.getDireccion().getCalle(),
                        entrega.getDireccion().getNumero(),
                        entrega.getDireccion().getCiudad(),
                        entrega.getDireccion().getProvincia()
                ),
                new EntidadBeneficiariaResponse(
                        entrega.getEntidadBeneficiaria().getRazonSocial(),
                        new DireccionResponse(
                                entrega.getEntidadBeneficiaria().getDireccion().getCalle(),
                                entrega.getEntidadBeneficiaria().getDireccion().getNumero(),
                                entrega.getEntidadBeneficiaria().getDireccion().getCiudad(),
                                entrega.getEntidadBeneficiaria().getDireccion().getProvincia()
                        )
                ),
                new DonacionResponse(
                        entrega.getDonacion().getId(),
                        entrega.getDonacion().getDescripcion()
                )
        );
    }

    private void validateRequest(EntregaRequest request) {
        if (request == null) throw new BusinessException("El body de la entrega es obligatorio");
        if (request.direccion() == null) {
            throw new BusinessException("La direccion de la entrega es obligatoria");
        }
        validateDireccionRequest(request.direccion());
        if (request.entidadBeneficiaria() == null) {
            throw new BusinessException("La entidad beneficiaria de la entrega es obligatoria");
        }
        if (request.entidadBeneficiaria().razonSocial() == null || request.entidadBeneficiaria().razonSocial().isBlank()) {
            throw new BusinessException("La razon social de la entidad beneficiaria es obligatoria");
        }
        if (request.entidadBeneficiaria().direccion() == null) {
            throw new BusinessException("La direccion de la entidad beneficiaria es obligatoria");
        }
        validateDireccionRequest(request.entidadBeneficiaria().direccion());
        if (request.donacion() == null) {
            throw new BusinessException("La donacion de la entrega es obligatoria");
        }
        if (request.donacion().id() == null) {
            throw new BusinessException("El id de la donacion es obligatorio");
        }
        if (request.donacion().descripcion() == null || request.donacion().descripcion().isBlank()) {
            throw new BusinessException("La descripcion de la donacion es obligatoria");
        }
    }

    private void validateDireccionRequest(DireccionRequest request) {
        if (request.calle() == null || request.calle().isBlank()) {
            throw new BusinessException("La calle es obligatoria");
        }
        if (request.numero() == null || request.numero().isBlank()) {
            throw new BusinessException("El numero es obligatorio");
        }
        if (request.ciudad() == null || request.ciudad().isBlank()) {
            throw new BusinessException("La ciudad es obligatoria");
        }
        if (request.provincia() == null || request.provincia().isBlank()) {
            throw new BusinessException("La provincia es obligatoria");
        }
    }
}
