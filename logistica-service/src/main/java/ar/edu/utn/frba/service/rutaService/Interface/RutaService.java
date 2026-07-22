package ar.edu.utn.frba.service.rutaService.Interface;

import ar.edu.utn.frba.dtos.ruta.RutaCreateRequest;
import ar.edu.utn.frba.dtos.ruta.EntregaExitosaRequest;
import ar.edu.utn.frba.dtos.ruta.EntregaFallidaRequest;
import ar.edu.utn.frba.dtos.ruta.EntregaNoRecibidaRequest;
import ar.edu.utn.frba.dtos.ruta.RutaResponse;
import ar.edu.utn.frba.dtos.ruta.RutaUpdateRequest;

import java.util.List;

public interface RutaService {

    List<RutaResponse> findAllRutas();

    RutaResponse findRutaById(Long id);

    RutaResponse createRuta(RutaCreateRequest request);

    RutaResponse updateRuta(RutaUpdateRequest request);

    void deleteRutaById(Long id);

    RutaResponse iniciarRuta(Long id);

    RutaResponse finalizarRuta(Long id);

    RutaResponse confirmarEntregaExitosa(Long rutaId, Long entregaId, EntregaExitosaRequest request);

    RutaResponse registrarEntregaFallida(Long rutaId, Long entregaId, EntregaFallidaRequest request);

    RutaResponse marcarEntregaNoRecibida(Long rutaId, Long entregaId, EntregaNoRecibidaRequest request);

    RutaResponse volverEntregaAPendiente(Long rutaId, Long entregaId);
}
