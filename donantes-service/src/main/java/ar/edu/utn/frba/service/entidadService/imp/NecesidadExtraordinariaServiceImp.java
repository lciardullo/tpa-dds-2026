package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.NecesidadExtraordinaria;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaCreateResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadExtraordinariaUpdateRequest;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadExtraoridinariaRepository;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import ar.edu.utn.frba.service.entidadService.Interface.NecesidadExtraordinariaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NecesidadExtraordinariaServiceImp implements NecesidadExtraordinariaService {

    private final NecesidadExtraoridinariaRepository necesidadExtraordinariaRepository;
    private final EntidadBeneficiariaService entidadBeneficiariaService;

    public NecesidadExtraordinariaServiceImp(NecesidadExtraoridinariaRepository necesidadExtraordinariaRepository,
                                             EntidadBeneficiariaService entidadBeneficiariaService) {
        this.necesidadExtraordinariaRepository = necesidadExtraordinariaRepository;
        this.entidadBeneficiariaService = entidadBeneficiariaService;
    }

    @Override
    public NecesidadExtraordinariaResponse crearNecesidadExtraordinaria(NecesidadExtraordinariaCreateResponse request) {
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadOrThrow(request.idEntidadBeneficiaria());
        NecesidadExtraordinaria necesidadExtraordinaria = new NecesidadExtraordinaria(
                request.subCategoria(),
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
        necesidadExtraordinaria.setSubCategoria(request.subCategoria());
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
                necesidadExtraordinaria.getSubCategoria(),
                necesidadExtraordinaria.getCantRequerida()
        );
    }

    public NecesidadExtraordinaria getEntidadOrThrow(Long id) {
        return necesidadExtraordinariaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro la necesidad extraordinaria con id " + id));
    }
}
