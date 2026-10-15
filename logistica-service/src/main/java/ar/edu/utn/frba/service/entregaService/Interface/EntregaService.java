package ar.edu.utn.frba.service.entregaService.Interface;

import ar.edu.utn.frba.dtos.entrega.EntregaRequest;
import ar.edu.utn.frba.dtos.entrega.EntregaResponse;

import java.util.List;

public interface EntregaService {

    List<EntregaResponse> findAll();

    EntregaResponse findById(Long id);

    EntregaResponse create(EntregaRequest request);

    EntregaResponse update(Long id, EntregaRequest request);

    void deleteById(Long id);
    void actualizarFotos(Long id, List<String> fotos, boolean publicas);
}
