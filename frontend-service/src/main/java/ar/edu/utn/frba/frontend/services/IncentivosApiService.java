package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DonacionesMensualesDTO;

import ar.edu.utn.frba.frontend.dto.InsigniaDTO;
import ar.edu.utn.frba.frontend.dto.MetricasDTO;
import ar.edu.utn.frba.frontend.dto.MisionDTO;
import ar.edu.utn.frba.frontend.dto.RankingDTO;
import ar.edu.utn.frba.frontend.dto.MisionCatalogoDTO;
import ar.edu.utn.frba.frontend.dto.MisionCreateDTO;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class IncentivosApiService {
    public List<DonacionesMensualesDTO> historial(UUID donanteId) {
        return apiCaller.getListInterno(incentivosServiceUrl + "/metricas/" + donanteId + "/historial",
                DonacionesMensualesDTO.class);
    }
    public List<InsigniaDTO> catalogoInsignias() {
        var resultado = apiCaller.getList(incentivosServiceUrl + "/insignias", InsigniaDTO.class);
        return resultado == null ? List.of() : resultado;
    }
    public void actualizarImagenInsignia(Long id, String url) {
        apiCaller.patch(incentivosServiceUrl + "/insignias/" + id + "/imagen", java.util.Map.of("imagenBaseUrl", url), Void.class);
    }

    private final WebApiCallerService apiCaller;
    private final String incentivosServiceUrl;

    public IncentivosApiService(
            WebApiCallerService apiCaller,
            @Value("${services.incentivos.base-url}") String incentivosServiceUrl) {
        this.apiCaller = apiCaller;
        this.incentivosServiceUrl = incentivosServiceUrl;
    }

    // Falla si el ranking de ese mes todavía no se generó.
    public RankingDTO obtenerRankingMensual(int anio, int mes) {
        return apiCaller.get(incentivosServiceUrl + "/rankings/mensual/" + anio + "/" + mes, RankingDTO.class);
    }

    public RankingDTO generarRankingMensual(int anio, int mes) {
        return apiCaller.postSinBody(incentivosServiceUrl + "/rankings/mensual/" + anio + "/" + mes, RankingDTO.class);
    }

    public RankingDTO obtenerRankingHistorico() {
        return apiCaller.get(incentivosServiceUrl + "/rankings/historico", RankingDTO.class);
    }

    public RankingDTO generarRankingHistorico() {
        return apiCaller.postSinBody(incentivosServiceUrl + "/rankings/historico", RankingDTO.class);
    }

    public List<MisionCatalogoDTO> catalogoMisiones() {
        var resultado = apiCaller.getList(incentivosServiceUrl + "/misiones", MisionCatalogoDTO.class);
        return resultado == null ? List.of() : resultado;
    }

    public MisionCatalogoDTO crearMision(MisionCreateDTO request) {
        return apiCaller.post(incentivosServiceUrl + "/misiones", request, MisionCatalogoDTO.class);
    }

    public void eliminarMision(Long id) {
        apiCaller.delete(incentivosServiceUrl + "/misiones/" + id);
    }

    public void actualizarImagenMision(Long id, String url) {
        apiCaller.patch(incentivosServiceUrl + "/misiones/" + id + "/imagen", java.util.Map.of("imagenBaseUrl", url), Void.class);
    }

    public List<MisionDTO> obtenerMisiones(UUID donanteId) {
        List<MisionDTO> response = apiCaller.getList(incentivosServiceUrl + "/misiones/" + donanteId, MisionDTO.class);
        return response != null ? response : List.of();
    }

    public List<InsigniaDTO> obtenerInsignias(UUID donanteId) {
        List<InsigniaDTO> response = apiCaller.getList(incentivosServiceUrl + "/insignias/" + donanteId, InsigniaDTO.class);
        return response != null ? response : List.of();
    }

    public MetricasDTO obtenerMetricas(UUID donanteId) {
        return apiCaller.get(incentivosServiceUrl + "/metricas/" + donanteId, MetricasDTO.class);
    }

    public List<RankingDTO.PosicionRankingDTO> obtenerTopTresMensual(int anio, int mes) {
        List<RankingDTO.PosicionRankingDTO> response = apiCaller.getList(
                incentivosServiceUrl + "/rankings/mensual/" + anio + "/" + mes + "/top-tres",
                RankingDTO.PosicionRankingDTO.class);
        return response != null ? response : List.of();
    }
}
