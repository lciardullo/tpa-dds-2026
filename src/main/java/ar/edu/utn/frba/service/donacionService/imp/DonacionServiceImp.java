package ar.edu.utn.frba.service.donacionService.imp;

import ar.edu.utn.frba.dtos.donacion.DonacionCreateRequest;
import ar.edu.utn.frba.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dtos.donacion.DonacionUpdateRequest;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonacionServiceImp implements DonacionService {

    @Override
    public void crearDonacion() {

    }

    @Override
    public List<DonacionResponse> findAll(){
        return null;
    }

    @Override
    public DonacionResponse findById(Long id){
        return null;
    }

    @Override
    public DonacionResponse create(DonacionCreateRequest request){
        return null;
    }

    @Override
    public DonacionResponse update(DonacionUpdateRequest request){
        return null;
    }

    @Override
    public void deleteById(Long id){}

}
