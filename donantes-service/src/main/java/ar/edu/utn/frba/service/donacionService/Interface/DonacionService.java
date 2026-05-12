package ar.edu.utn.frba.service.donacionService.Interface;

import ar.edu.utn.frba.dtos.donacion.DonacionCreateRequest;
import ar.edu.utn.frba.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dtos.donacion.DonacionUpdateRequest;

import java.util.List;

public interface DonacionService {
    void crearDonacion();

    List<DonacionResponse> findAll();

    DonacionResponse findById(Long id);

    DonacionResponse create(DonacionCreateRequest request);

    DonacionResponse update(DonacionUpdateRequest request);

    void deleteById(Long id);
}
