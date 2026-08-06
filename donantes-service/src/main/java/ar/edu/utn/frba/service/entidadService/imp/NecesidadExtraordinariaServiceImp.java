package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.NecesidadExtraordinaria;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaCreateRequest;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaUpdateRequest;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadExtraoridinariaRepository;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadExtraordinariaService;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import ar.edu.utn.frba.mappers.CategoriaDtoMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadExtraordinariaServiceImp implements NecesidadExtraordinariaService {

    private final NecesidadExtraoridinariaRepository necesidadExtraordinariaRepository;
    private final EntidadBeneficiariaService entidadBeneficiariaService;
    private final CategoriaService categoriaService;

    public NecesidadExtraordinariaServiceImp(NecesidadExtraoridinariaRepository necesidadExtraordinariaRepository,
                                             EntidadBeneficiariaService entidadBeneficiariaService,
                                             CategoriaService categoriaService) {
        this.necesidadExtraordinariaRepository = necesidadExtraordinariaRepository;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
        this.categoriaService = categoriaService;
    }

    @Override
    public NecesidadExtraordinariaResponse crearNecesidadExtraordinaria(NecesidadExtraordinariaCreateRequest request) {
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadOrThrow(request.idEntidadBeneficiaria());
        NecesidadExtraordinaria necesidadExtraordinaria = new NecesidadExtraordinaria(
                categoriaService.getSubCategoria(request.subCategoriaId()),
                request.descripcion(),
                request.cantRequerida()
        );

        entidadBeneficiaria.getNecesidadesExtraordinarias().add(necesidadExtraordinaria);
        entidadBeneficiariaService.save(entidadBeneficiaria);
        necesidadExtraordinariaRepository.save(necesidadExtraordinaria);
        return toResponse(necesidadExtraordinaria);
    }

    @Override
    public List<NecesidadExtraordinariaResponse> findAll() {
        return necesidadExtraordinariaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public NecesidadExtraordinariaResponse findById(Long id) {
        return toResponse(getEntidadOrThrow(id));
    }

    @Override
    public NecesidadExtraordinariaResponse update(NecesidadExtraordinariaUpdateRequest request) {
        NecesidadExtraordinaria necesidadExtraordinaria = getEntidadOrThrow(request.id());
        necesidadExtraordinaria.setSubCategoria(categoriaService.getSubCategoria(request.subCategoriaId()));
        necesidadExtraordinaria.setDescripcion(request.descripcion());
        necesidadExtraordinaria.setCantRequerida(request.cantRequerida());

        necesidadExtraordinariaRepository.save(necesidadExtraordinaria);
        return toResponse(necesidadExtraordinaria);
    }

    @Override
    public void deleteById(Long id) {
        necesidadExtraordinariaRepository.delete(getEntidadOrThrow(id));
    }

    private NecesidadExtraordinariaResponse toResponse(NecesidadExtraordinaria necesidadExtraordinaria) {
        return new NecesidadExtraordinariaResponse(
                necesidadExtraordinaria.getDescripcion(),
                CategoriaDtoMapper.toResponse(necesidadExtraordinaria.getSubCategoria()),
                necesidadExtraordinaria.getCantRequerida()
        );
    }

    public NecesidadExtraordinaria getEntidadOrThrow(Long id) {
        return necesidadExtraordinariaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la necesidad extraordinaria con id " + id));
    }
}
