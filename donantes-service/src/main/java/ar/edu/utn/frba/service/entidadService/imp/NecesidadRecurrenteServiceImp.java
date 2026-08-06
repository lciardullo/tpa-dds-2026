package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteCreateRequest;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteUpdateRequest;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadRecurrenteRepository;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadRecurrenteService;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import ar.edu.utn.frba.mappers.CategoriaDtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadRecurrenteServiceImp implements NecesidadRecurrenteService {

    private final NecesidadRecurrenteRepository necesidadRecurrenteRepository;
    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final CategoriaService categoriaService;

    public NecesidadRecurrenteServiceImp(NecesidadRecurrenteRepository necesidadRecurrenteRepository,
        EntidadBeneficiariaService entidadBeneficiariaService, CategoriaService categoriaService){
        this.necesidadRecurrenteRepository = necesidadRecurrenteRepository;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
        this.categoriaService = categoriaService;

    }
    @Override
    public NecesidadRecurrenteResponse crearNecesidadRecurrente(NecesidadRecurrenteCreateRequest request){
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadOrThrow(request.idEntidadBeneficiaria());
        NecesidadRecurrente necesidadRecurrente = new NecesidadRecurrente(categoriaService.getSubCategoria(request.subCategoriaId()), request.descripcion(), request.cantRequerida(), request.frecuencia());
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
        necesidadRecurrente.setSubCategoria(categoriaService.getSubCategoria(request.subCategoriaId()));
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
                CategoriaDtoMapper.toResponse(necesidadRecurrente.getSubCategoria()),
                necesidadRecurrente.getCantRequerida(),
                necesidadRecurrente.getFrecuencia()
        );
    }

    public NecesidadRecurrente getEntidadOrThrow(Long id) {
        return necesidadRecurrenteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la necesidad recurrente con id " + id));
    }

}
