package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteCreateResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteUpdateRequest;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadRecurrenteRepository;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadRecurrenteService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadRecurrenteServiceImp implements NecesidadRecurrenteService {

    private final NecesidadRecurrenteRepository necesidadRecurrenteRepository;
    private final EntidadBeneficiariaService entidadBeneficiariaService;

    public NecesidadRecurrenteServiceImp(NecesidadRecurrenteRepository necesidadRecurrenteRepository,
        EntidadBeneficiariaService entidadBeneficiariaService){
        this.necesidadRecurrenteRepository = necesidadRecurrenteRepository;
        this.entidadBeneficiariaService = entidadBeneficiariaService;

    }
    @Override
    public NecesidadRecurrenteResponse crearNecesidadRecurrente(NecesidadRecurrenteCreateResponse request){
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadOrThrow(request.idEntidadBeneficiaria());
        NecesidadRecurrente necesidadRecurrente = new NecesidadRecurrente(request.subCategoria(), request.descripcion(), request.cantRequerida(), request.frecuencia());
        entidadBeneficiaria.getNecesidadesRecurrentes().add(necesidadRecurrente);
        entidadBeneficiariaService.save(entidadBeneficiaria);
        necesidadRecurrenteRepository.save(necesidadRecurrente);
        return toResponse(necesidadRecurrente);
    }

    @Override
    public List<NecesidadRecurrenteResponse> findAll(){
        return necesidadRecurrenteRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public NecesidadRecurrenteResponse findById(Long id){
        return toResponse(getEntidadOrThrow(id));
    }

    @Override
    public NecesidadRecurrenteResponse update(NecesidadRecurrenteUpdateRequest request) {
        NecesidadRecurrente necesidadRecurrente = getEntidadOrThrow(request.id());
        necesidadRecurrente.setSubCategoria(request.subCategoria());
        necesidadRecurrente.setDescripcion(request.descripcion());
        necesidadRecurrente.setCantRequerida(request.cantRequerida());
        necesidadRecurrente.setFrecuencia(request.frecuencia());

        necesidadRecurrenteRepository.save(necesidadRecurrente);
        return toResponse(necesidadRecurrente);
    }

    @Override
    public void deleteById(Long id){
        necesidadRecurrenteRepository.delete(getEntidadOrThrow(id));
    }

    private NecesidadRecurrenteResponse toResponse(NecesidadRecurrente necesidadRecurrente){
        return new NecesidadRecurrenteResponse(
                necesidadRecurrente.getDescripcion(),
                necesidadRecurrente.getSubCategoria(),
                necesidadRecurrente.getCantRequerida(),
                necesidadRecurrente.getFrecuencia()
        );
    }

    public NecesidadRecurrente getEntidadOrThrow(Long id) {
        return necesidadRecurrenteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la necesidad recurrente con id " + id));
    }

}
