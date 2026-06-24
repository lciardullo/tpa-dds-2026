package ar.edu.utn.frba.service.donacionService.Interface;

import ar.edu.utn.frba.dtos.donacion.DonacionCreateRequest;
import ar.edu.utn.frba.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dtos.donacion.DonacionSegmentadaResponse;
import ar.edu.utn.frba.dtos.donacion.DonacionUpdateRequest;

import java.util.List;

public interface DonacionService {
    List<DonacionResponse> findAll();

    DonacionResponse findById(Long id);

    List<DonacionSegmentadaResponse> create(DonacionCreateRequest request);

    DonacionResponse update(DonacionUpdateRequest request);

    void deleteById(Long id);

    void marcarListaParaEntregar (Long id);

    void marcarEnTraslado(Long id);
}
