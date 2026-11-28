package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.ActualizarEntregaDTO;
import ar.edu.utn.frba.frontend.dto.CamionCreateDTO;
import ar.edu.utn.frba.frontend.dto.CamionDTO;
import ar.edu.utn.frba.frontend.dto.CamionUpdateDTO;
import ar.edu.utn.frba.frontend.dto.EntregaDTO;
import ar.edu.utn.frba.frontend.dto.RutaDTO;
import ar.edu.utn.frba.frontend.dto.SolicitudPlanificacionDTO;
import ar.edu.utn.frba.frontend.dto.UbicacionCamionDTO;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LogisticaApiService {

    private final WebApiCallerService apiCaller;
    private final String logisticaServiceUrl;

    public LogisticaApiService(
            WebApiCallerService apiCaller,
            @Value("${services.logistica.base-url}") String logisticaServiceUrl) {
        this.apiCaller = apiCaller;
        this.logisticaServiceUrl = logisticaServiceUrl;
    }

    public List<EntregaDTO> obtenerEntregas() {
        return orVacia(apiCaller.getList(logisticaServiceUrl + "/api/v1/entregas", EntregaDTO.class));
    }

    public record EntregaSegmento(Long id, Long segmento, String estado, java.time.LocalDateTime fechaEntrega,
                                  List<String> fotos, boolean fotosPublicas) {}

    public List<EntregaSegmento> entregasPorSegmentos(List<Long> segmentos) {
        if (segmentos.isEmpty()) return List.of();
        var url = org.springframework.web.util.UriComponentsBuilder
                .fromUriString(logisticaServiceUrl + "/api/v1/entregas/por-segmentos");
        segmentos.forEach(id -> url.queryParam("segmento", id));
        return orVacia(apiCaller.getList(url.build().toUri(), EntregaSegmento.class));
    }

    public List<ar.edu.utn.frba.frontend.dto.ChoferDTO> obtenerChoferes() {
        return orVacia(apiCaller.getList(logisticaServiceUrl + "/api/v1/choferes", ar.edu.utn.frba.frontend.dto.ChoferDTO.class));
    }

    public ar.edu.utn.frba.frontend.dto.Pagina<ar.edu.utn.frba.frontend.dto.ChoferDTO> choferes(String buscar, int pagina) {
        var url = WebApiCallerService.pagina(logisticaServiceUrl + "/api/v1/choferes/pagina",
                pagina, ar.edu.utn.frba.frontend.dto.Pagina.TAMANIO).queryParam("buscar", "{buscar}")
                .encode().buildAndExpand(buscar).toUri();
        return apiCaller.getPagina(url, ar.edu.utn.frba.frontend.dto.ChoferDTO.class);
    }

    public void crearChofer(ar.edu.utn.frba.frontend.dto.ChoferForm form) {
        apiCaller.post(logisticaServiceUrl + "/api/v1/choferes", form, Void.class);
    }

    public void actualizarChofer(Long id, ar.edu.utn.frba.frontend.dto.ChoferForm form) {
        apiCaller.put(logisticaServiceUrl + "/api/v1/choferes", java.util.Map.of("id", id,
                "nombre", form.nombre(), "apellido", form.apellido(), "dni", form.dni(), "telefono", form.telefono()), Void.class);
    }

    public void darDeBajaChofer(Long id) {
        apiCaller.patchSinBody(logisticaServiceUrl + "/api/v1/choferes/" + id + "/baja", Void.class);
    }

    public void eliminarChofer(Long id) {
        apiCaller.delete(logisticaServiceUrl + "/api/v1/choferes/" + id);
    }

    public void asignarChofer(Long rutaId, Long choferId) {
        apiCaller.patch(logisticaServiceUrl + "/api/v1/rutas/" + rutaId + "/chofer",
                java.util.Map.of("choferId", choferId), Void.class);
    }

    public RutaDTO obtenerRuta(Long id) {
        return apiCaller.get(logisticaServiceUrl + "/api/v1/rutas/" + id, RutaDTO.class);
    }

    public void actualizarFotosEntrega(Long id, List<String> fotos, boolean publicas) {
        apiCaller.patchDeEntidad(logisticaServiceUrl + "/api/v1/entregas/" + id + "/fotos", java.util.Map.of("fotos", fotos, "publicas", publicas), Void.class);
    }

    public List<CamionDTO> obtenerCamiones() {
        return orVacia(apiCaller.getList(logisticaServiceUrl + "/api/v1/camiones", CamionDTO.class));
    }

    public void crearCamion(CamionCreateDTO request) {
        apiCaller.post(logisticaServiceUrl + "/api/v1/camiones", request, Void.class);
    }

    public void actualizarCamion(CamionUpdateDTO request) {
        apiCaller.put(logisticaServiceUrl + "/api/v1/camiones", request, Void.class);
    }

    public void eliminarCamion(Long id) {
        apiCaller.delete(logisticaServiceUrl + "/api/v1/camiones/" + id);
    }

    public void vincularGps(Long id, String identificadorGps) {
        apiCaller.put(logisticaServiceUrl + "/api/v1/camiones/" + id + "/gps",
                java.util.Map.of("identificadorGps", identificadorGps == null ? "" : identificadorGps), Void.class);
    }

    public List<RutaDTO> obtenerRutas() {
        return orVacia(apiCaller.getList(logisticaServiceUrl + "/api/v1/rutas", RutaDTO.class));
    }

    public void iniciarRuta(Long id) {
        actualizarEstadoRuta(id, "INICIAR");
    }

    public void finalizarRuta(Long id) {
        actualizarEstadoRuta(id, "FINALIZAR");
    }

    private void actualizarEstadoRuta(Long id, String accion) {
        if (id == null || id <= 0) throw new IllegalArgumentException("La ruta elegida no es válida.");
        apiCaller.patch(logisticaServiceUrl + "/api/v1/rutas/" + id, java.util.Map.of("accion", accion), RutaDTO.class);
    }

    public List<UbicacionCamionDTO> obtenerUltimasUbicaciones() {
        return orVacia(apiCaller.getList(
                logisticaServiceUrl + "/api/v1/logistica/monitoreo/ubicaciones/ultimas", UbicacionCamionDTO.class));
    }

    // Pide al planificador externo que arme las rutas; responde 202 y las rutas llegan después por callback.
    public SolicitudPlanificacionDTO solicitarPlanificacion() {
        return apiCaller.postSinBody(
                logisticaServiceUrl + "/api/v1/logistica/planificador/solicitudes", SolicitudPlanificacionDTO.class);
    }

    // accion: CONFIRMAR | FALLAR | NO_RECIBIDA | VOLVER_A_PENDIENTE (el back exige motivo para NO_RECIBIDA).
    public void actualizarEntrega(Long rutaId, Long entregaId, ActualizarEntregaDTO request) {
        apiCaller.patch(logisticaServiceUrl + "/api/v1/rutas/" + rutaId + "/entregas/" + entregaId, request, RutaDTO.class);
    }

    // BeneficiariaPortalService comprueba que la entrega pertenece a la entidad de la sesión.
    public void actualizarEntregaDelPortal(Long rutaId, Long entregaId, ActualizarEntregaDTO request) {
        apiCaller.patchDelPortal(logisticaServiceUrl + "/api/v1/rutas/" + rutaId + "/entregas/" + entregaId, request, RutaDTO.class);
    }

    private <T> List<T> orVacia(List<T> lista) {
        return lista != null ? lista : List.of();
    }
}
