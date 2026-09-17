package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.RankingDonantes;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.mision.Mision;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import ar.edu.utn.frba.dto.response.RankingDonantesResponse;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.repository.imp.RankingJpaRepository;
import ar.edu.utn.frba.service.rankingService.imp.RankingServiceImp;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RankingServiceImpTest {

    @Test
    void deberiaGenerarYPersistirRankingMensual() {
        Fixture fixture = fixture(List.of(
                crearDonante("Lucas", 3, 2026, 5, BigDecimal.TEN),
                crearDonante("Ana", 1, 2026, 5, BigDecimal.ONE),
                crearDonante("Bruno", 2, 2026, 5, BigDecimal.ONE),
                crearDonante("Carla", 4, 2026, 5, BigDecimal.ONE)
        ));

        RankingDonantesResponse response = fixture.service.generarRankingMensual(2026, 5);

        assertEquals(4, response.posiciones().size());
        assertEquals("Carla", response.posiciones().getFirst().nombre());
        assertEquals(2026, fixture.service.obtenerRankingMensual(2026, 5).anio());
    }

    @Test
    void deberiaObtenerTopTresDelRankingMensual() {
        Fixture fixture = fixture(List.of(
                crearDonante("Lucas", 3, 2026, 5, BigDecimal.TEN),
                crearDonante("Ana", 1, 2026, 5, BigDecimal.ONE),
                crearDonante("Bruno", 2, 2026, 5, BigDecimal.ONE),
                crearDonante("Carla", 4, 2026, 5, BigDecimal.ONE)
        ));

        fixture.service.generarRankingMensual(2026, 5);

        assertEquals(3, fixture.service.obtenerTopTresRankingMensual(2026, 5).size());
        assertEquals("Carla", fixture.service.obtenerTopTresRankingMensual(2026, 5).getFirst().nombre());
    }

    @Test
    void deberiaGenerarYPersistirRankingHistorico() {
        Fixture fixture = fixture(List.of(
                crearDonante("Lucas", 4, 2026, 5, BigDecimal.TEN),
                crearDonante("Ana", 2, 2026, 4, BigDecimal.ONE)
        ));

        RankingDonantesResponse response = fixture.service.generarRankingHistorico();

        assertEquals(2, response.posiciones().size());
        assertEquals("Lucas", response.posiciones().getFirst().nombre());
        assertEquals(0, fixture.service.obtenerRankingHistorico().anio());
    }

    private Fixture fixture(List<Donante> donantes) {
        DonanteJpaRepository donanteRepository = mock(DonanteJpaRepository.class);
        RankingJpaRepository rankingRepository = mock(RankingJpaRepository.class);
        Map<UUID, Donante> porId = donantes.stream().collect(java.util.stream.Collectors.toMap(Donante::getDonanteId, donante -> donante));
        AtomicReference<RankingDonantes> ultimoRanking = new AtomicReference<>();

        when(donanteRepository.findAll()).thenReturn(donantes);
        when(donanteRepository.findByDonanteId(any(UUID.class)))
                .thenAnswer(invocation -> Optional.ofNullable(porId.get(invocation.getArgument(0))));
        when(rankingRepository.save(any(RankingDonantes.class))).thenAnswer(invocation -> {
            RankingDonantes ranking = invocation.getArgument(0);
            ultimoRanking.set(ranking);
            return ranking;
        });
        when(rankingRepository.findTopByPeriodo_AnioAndPeriodo_MesOrderByGeneradoEnDesc(anyInt(), anyInt()))
                .thenAnswer(invocation -> Optional.ofNullable(ultimoRanking.get()));
        return new Fixture(new RankingServiceImp(donanteRepository, rankingRepository));
    }

    private Donante crearDonante(String nombre, int misionesCompletadas, int anio, int mes, BigDecimal impacto) {
        Donante donante = new Donante();
        donante.setDonanteId(UUID.randomUUID());
        donante.setNombre(nombre);
        donante.setCategoriaActual(CategoriaDonante.SOSTENEDOR);
        donante.setImpactoAcumulado(impacto);
        donante.setUltimaActualizacion(LocalDateTime.now());
        donante.setTotalDonacionesHistoricas(misionesCompletadas);
        donante.setTotalMisionesCumplidas(misionesCompletadas);
        for (int i = 0; i < misionesCompletadas; i++) {
            ProgresoMision progreso = new ProgresoMision();
            progreso.setEstado(EstadoProgresoMision.COMPLETADA);
            progreso.setCompletadaEn(LocalDateTime.of(anio, mes, Math.min(i + 1, 28), 10, 0));
            progreso.setMision(new TestMision((long) i + 1, "Mision " + i, "Descripcion"));
            donante.getProgresosMisiones().add(progreso);
        }
        return donante;
    }

    private record Fixture(RankingServiceImp service) {}

    private static class TestMision extends Mision {
        private TestMision(Long id, String nombre, String descripcion) {
            this.id = id;
            this.nombre = nombre;
            this.descripcion = descripcion;
        }

        @Override
        public void actualizarProgreso(ProgresoMision progreso, DonacionProcesada donacion) {
        }
    }
}
