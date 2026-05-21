package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteCreateResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteResponse;
import ar.edu.utn.frba.dtos.Necesidad.NecesidadRecurrenteUpdateRequest;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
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
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadOrThrow(idEntidadBeneficiaria);
        NecesidadRecurrente necesidadRecurrente1 = new NecesidadRecurrente(request.);
        entidadBeneficiaria.setNecesidadesRecurrentes();
        return null;
    }

    @Override
    public List<NecesidadRecurrenteResponse> findAll(Long idEntidadBeneficiaria){
        EntidadBeneficiaria entidadBeneficiaria = entidadBeneficiariaService.getEntidadOrThrow(idEntidadBeneficiaria);
        return entidadBeneficiaria.getNecesidadesRecurrentes().stream().map(this::toResponse).toList();
    }

    @Override
    public NecesidadRecurrenteResponse findById(Long id){
        return null;
    }

    @Override
    public NecesidadRecurrenteResponse update(NecesidadRecurrenteUpdateRequest request){
        return null;
    }

    @Override
    public void deleteById(Long id){
    }

    private NecesidadRecurrenteResponse toResponse(NecesidadRecurrente necesidadRecurrente){
        return null;
    }
}
