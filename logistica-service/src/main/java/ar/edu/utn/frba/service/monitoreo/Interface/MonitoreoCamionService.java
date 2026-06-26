package ar.edu.utn.frba.service.monitoreo.Interface;

import ar.edu.utn.frba.dtos.monitoreo.ReporteUbicacionRequest;
import ar.edu.utn.frba.dtos.monitoreo.UbicacionCamionResponse;

import java.util.List;

public interface MonitoreoCamionService {

    UbicacionCamionResponse registrarUbicacion(ReporteUbicacionRequest request);

    List<UbicacionCamionResponse> obtenerUltimasUbicaciones();

    UbicacionCamionResponse obtenerUltimaUbicacionDeCamion(Long camionId);
}
