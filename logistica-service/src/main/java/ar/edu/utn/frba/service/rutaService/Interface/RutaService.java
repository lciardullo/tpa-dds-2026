package ar.edu.utn.frba.service.rutaService.Interface;

import ar.edu.utn.frba.dtos.ruta.RutaCreateRequest;
import ar.edu.utn.frba.dtos.ruta.ActualizarEntregaRequest;
import ar.edu.utn.frba.dtos.ruta.ActualizarEstadoRutaRequest;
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

    RutaResponse asignarChofer(Long rutaId, Long choferId);

    void deleteRutaById(Long id);

    RutaResponse iniciarRuta(Long id);

    RutaResponse finalizarRuta(Long id);

    RutaResponse actualizarEstadoRuta(Long id, ActualizarEstadoRutaRequest request);

    RutaResponse actualizarEntrega(Long rutaId, Long entregaId, ActualizarEntregaRequest request);

    RutaResponse confirmarEntregaExitosa(Long rutaId, Long entregaId, EntregaExitosaRequest request);

    RutaResponse registrarEntregaFallida(Long rutaId, Long entregaId, EntregaFallidaRequest request);

    RutaResponse marcarEntregaNoRecibida(Long rutaId, Long entregaId, EntregaNoRecibidaRequest request);

    RutaResponse volverEntregaAPendiente(Long rutaId, Long entregaId);
}
