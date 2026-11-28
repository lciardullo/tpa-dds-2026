package ar.edu.utn.frba.service.entregaService.Interface;

import ar.edu.utn.frba.dtos.entrega.EntregaRequest;
import ar.edu.utn.frba.dtos.entrega.EntregaResponse;

import java.util.List;

public interface EntregaService {

    List<EntregaResponse> findAll();

    record ResumenSegmento(Long id, Long segmento, String estado, java.time.LocalDateTime fechaEntrega,
                           List<String> fotos, boolean fotosPublicas) {}

    List<ResumenSegmento> porSegmentos(List<Long> segmentos);

    EntregaResponse findById(Long id);

    EntregaResponse create(EntregaRequest request);

    EntregaResponse update(Long id, EntregaRequest request);

    void deleteById(Long id);
    void actualizarFotos(Long id, List<String> fotos, boolean publicas);
}
