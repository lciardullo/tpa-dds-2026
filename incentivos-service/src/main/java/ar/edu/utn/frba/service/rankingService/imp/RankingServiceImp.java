package ar.edu.utn.frba.service.rankingService.imp;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.Periodo;
import ar.edu.utn.frba.domain.PosicionRanking;
import ar.edu.utn.frba.domain.RankingDonantes;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import ar.edu.utn.frba.dto.response.PosicionRankingResponse;
import ar.edu.utn.frba.dto.response.RankingDonantesResponse;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.RankingRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.repository.imp.RankingJpaRepository;
import ar.edu.utn.frba.service.rankingService.Interface.RankingService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class RankingServiceImp implements RankingService {

    private final DonanteJpaRepository donanteRepository;
    private final RankingJpaRepository rankingRepository;

    public RankingServiceImp(DonanteJpaRepository donanteRepository, RankingJpaRepository rankingRepository) {
        this.donanteRepository = donanteRepository;
        this.rankingRepository = rankingRepository;
    }

    @Override
    public RankingDonantesResponse generarRankingMensual(int anio, int mes) {
        YearMonth yearMonth = YearMonth.of(anio, mes);
        LocalDate fechaInicio = yearMonth.atDay(1);
        LocalDate fechaFin = yearMonth.atEndOfMonth();

        List<PosicionRanking> posiciones = donanteRepository.findAll().stream()
                .map(donante -> crearPosicionMensual(donante, fechaInicio, fechaFin))
                .filter(Objects::nonNull)
                .sorted(Comparator
                        .comparingInt(PosicionRanking::getMisionesCumplidasEnPeriodo)
                        .reversed()
                        .thenComparing(PosicionRanking::getNombreUsuario, String.CASE_INSENSITIVE_ORDER))
                .toList();

        RankingDonantes ranking = new RankingDonantes(
                new Periodo(anio, mes, fechaInicio, fechaFin),
                LocalDateTime.now(),
                asignarPosiciones(posiciones)
        );

        return toResponse(rankingRepository.save(ranking));
    }

    @Override
    public RankingDonantesResponse generarRankingHistorico() {
        List<Donante> donantesActivos = donanteRepository.findAll().stream()
                .filter(this::esDonanteActivo)
                .toList();

        LocalDate fechaInicio = LocalDate.of(2026, 4, 1);

        LocalDate fechaFin = LocalDate.now();

        List<PosicionRanking> posiciones = donantesActivos.stream()
                .map(this::crearPosicionHistorica)
                .sorted(Comparator
                        .comparingInt(PosicionRanking::getMisionesCumplidasEnPeriodo)
                        .reversed()
                        .thenComparing(this::impactoDelDonante, Comparator.reverseOrder())
                        .thenComparing(PosicionRanking::getNombreUsuario, String.CASE_INSENSITIVE_ORDER))
                .toList();

        RankingDonantes ranking = new RankingDonantes(
                new Periodo(0, 0, fechaInicio, fechaFin),
                LocalDateTime.now(),
                asignarPosiciones(posiciones)
        );

        return toResponse(rankingRepository.save(ranking));
    }

    @Override
    public RankingDonantesResponse obtenerRankingMensual(int anio, int mes) {
        return rankingRepository.findTopByPeriodo_AnioAndPeriodo_MesOrderByGeneradoEnDesc(anio, mes)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontro ranking mensual para " + anio + "-" + mes
                ));
    }

    @Override
    public List<PosicionRankingResponse> obtenerTopTresRankingMensual(int anio, int mes) {
        RankingDonantes ranking = rankingRepository.findTopByPeriodo_AnioAndPeriodo_MesOrderByGeneradoEnDesc(anio, mes)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No se encontro ranking mensual para " + anio + "-" + mes
                ));

        return ranking.obtenerTopTres().stream()
                .map(this::toPosicionResponse)
                .toList();
    }

    @Override
    public RankingDonantesResponse obtenerRankingHistorico() {
        return rankingRepository.findTopByPeriodo_AnioAndPeriodo_MesOrderByGeneradoEnDesc(0,0)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro ranking historico"));
    }

    private PosicionRanking crearPosicionMensual(Donante donante, LocalDate fechaInicio, LocalDate fechaFin) {
        int misionesCumplidas = (int) donante.getProgresosMisiones().stream()
                .filter(progreso -> progreso.getEstado() == EstadoProgresoMision.COMPLETADA)
                .map(ProgresoMision::getCompletadaEn)
                .filter(Objects::nonNull)
                .map(LocalDateTime::toLocalDate)
                .filter(fecha -> !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaFin))
                .count();

        if (misionesCumplidas == 0) {
            return null;
        }

        return new PosicionRanking(
                0,
                obtenerIdExterno(donante),
                donante.getNombre(),
                misionesCumplidas,
                donante.getCategoriaActual()
        );
    }

    private PosicionRanking crearPosicionHistorica(Donante donante) {
        return new PosicionRanking(
                0,
                obtenerIdExterno(donante),
                donante.getNombre(),
                donante.getTotalMisionesCumplidas(),
                donante.getCategoriaActual()
        );
    }

    private List<PosicionRanking> asignarPosiciones(List<PosicionRanking> posiciones) {
        for (int i = 0; i < posiciones.size(); i++) {
            posiciones.get(i).setPosicion(i + 1);
        }
        return posiciones;
    }

    private boolean esDonanteActivo(Donante donante) {
        return donante.getUltimaActualizacion() != null
                || donante.getTotalDonacionesHistoricas() > 0
                || donante.getTotalMisionesCumplidas() > 0;
    }

    private BigDecimal impactoDelDonante(PosicionRanking posicionRanking) {
        return donanteRepository.findById(posicionRanking.getDonanteId())
                .map(Donante::getImpactoAcumulado)
                .orElse(BigDecimal.ZERO);
    }

    private Long obtenerIdExterno(Donante donante) {
        return donante.getDonanteId() != null ? donante.getDonanteId() : donante.getId();
    }

    private RankingDonantesResponse toResponse(RankingDonantes ranking) {
        return new RankingDonantesResponse(
                ranking.getId(),
                ranking.getPeriodo().getAnio(),
                ranking.getPeriodo().getMes(),
                ranking.getPeriodo().getFechaInicio(),
                ranking.getPeriodo().getFechaFin(),
                ranking.getGeneradoEn(),
                ranking.getPosiciones().stream()
                        .map(this::toPosicionResponse)
                        .toList()
        );
    }

    private PosicionRankingResponse toPosicionResponse(PosicionRanking posicion) {
        return new PosicionRankingResponse(
                posicion.getDonanteId(),
                posicion.getNombreUsuario(),
                posicion.getPosicion(),
                posicion.getMisionesCumplidasEnPeriodo(),
                posicion.getCategoriaAlCierre()
        );
    }
}
