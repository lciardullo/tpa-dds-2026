package ar.edu.utn.frba.service.rutaService.Interface;

import ar.edu.utn.frba.dtos.camion.CamionCreateRequest;
import ar.edu.utn.frba.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dtos.camion.CamionUpdateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferCreateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferResponse;
import ar.edu.utn.frba.dtos.chofer.ChoferUpdateRequest;
import ar.edu.utn.frba.dtos.ruta.RutaCreateRequest;
import ar.edu.utn.frba.dtos.ruta.RutaResponse;
import ar.edu.utn.frba.dtos.ruta.RutaUpdateRequest;

import java.util.List;

public interface RutaService {

    List<CamionResponse> findAllCamiones();

    CamionResponse findCamionById(Long id);

    CamionResponse createCamion(CamionCreateRequest request);

    CamionResponse updateCamion(CamionUpdateRequest request);

    CamionResponse darDeBajaCamion(Long id);

    void deleteCamionById(Long id);

    List<ChoferResponse> findAllChoferes();

    ChoferResponse findChoferById(Long id);

    ChoferResponse createChofer(ChoferCreateRequest request);

    ChoferResponse updateChofer(ChoferUpdateRequest request);

    ChoferResponse darDeBajaChofer(Long id);

    void deleteChoferById(Long id);

    List<RutaResponse> findAllRutas();

    RutaResponse findRutaById(Long id);

    RutaResponse createRuta(RutaCreateRequest request);

    RutaResponse updateRuta(RutaUpdateRequest request);

    void deleteRutaById(Long id);

    RutaResponse iniciarRuta(Long id);

    RutaResponse finalizarRuta(Long id);
}
