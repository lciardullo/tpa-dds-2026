package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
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
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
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
        Necesidad necesidadExtraordinaria = new Necesidad(TipoNecesidad.EXTRAORDINARIA,
                categoriaService.getSubCategoria(request.subCategoriaId()),
                request.descripcion(),
                request.cantRequerida(),
                null
        );

        entidadBeneficiaria.agregarNecesidadesExtraordinarias(necesidadExtraordinaria);
        return toResponse(necesidadExtraordinariaRepository.save(necesidadExtraordinaria));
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
        Necesidad necesidadExtraordinaria = getEntidadOrThrow(request.id());
        necesidadExtraordinaria.actualizarDatos(categoriaService.getSubCategoria(request.subCategoriaId()),
                request.descripcion(), request.cantRequerida(), null);

        necesidadExtraordinariaRepository.save(necesidadExtraordinaria);
        return toResponse(necesidadExtraordinaria);
    }

    @Override
    public void deleteById(Long id) {
        necesidadExtraordinariaRepository.delete(getEntidadOrThrow(id));
    }

    private NecesidadExtraordinariaResponse toResponse(Necesidad necesidadExtraordinaria) {
        return new NecesidadExtraordinariaResponse(
                necesidadExtraordinaria.getDescripcion(),
                CategoriaDtoMapper.toResponse(necesidadExtraordinaria.getSubCategoria()),
                necesidadExtraordinaria.getCantRequerida(),
                necesidadExtraordinaria.getEntidadBeneficiaria() == null ? null
                        : necesidadExtraordinaria.getEntidadBeneficiaria().getId(),
                necesidadExtraordinaria.getId(), necesidadExtraordinaria.getCantRecibida(), necesidadExtraordinaria.getCantPendiente(),
                necesidadExtraordinaria.getPorcentajeCubierto(), necesidadExtraordinaria.estaSatisfecha(),
                necesidadExtraordinaria.getInicioPeriodo(), necesidadExtraordinaria.getProximaRenovacion()
        );
    }

    public Necesidad getEntidadOrThrow(Long id) {
        return necesidadExtraordinariaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la necesidad extraordinaria con id " + id));
    }
}
