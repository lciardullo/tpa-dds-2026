package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.mision.Mision;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import ar.edu.utn.frba.dto.response.RankingDonantesResponse;
import ar.edu.utn.frba.repository.imp.DonanteRepositoryImp;
import ar.edu.utn.frba.repository.imp.RankingRepositoryImp;
import ar.edu.utn.frba.service.rankingService.imp.RankingServiceImp;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RankingServiceImpTest {

    @Test
    public void deberiaGenerarYPersistirRankingMensual() {
        DonanteRepositoryImp donanteRepository = new DonanteRepositoryImp();
        RankingRepositoryImp rankingRepository = new RankingRepositoryImp();
        RankingServiceImp service = new RankingServiceImp(donanteRepository, rankingRepository);

        Donante primerDonante = crearDonante(1L, "Lucas", 3, 2026, 5, BigDecimal.TEN);
        Donante segundoDonante = crearDonante(2L, "Ana", 1, 2026, 5, BigDecimal.ONE);

        donanteRepository.save(primerDonante);
        donanteRepository.save(segundoDonante);

        RankingDonantesResponse response = service.generarRankingMensual(2026, 5);

        assertEquals(2, response.posiciones().size());
        assertEquals("Lucas", response.posiciones().get(0).nombre());
        assertEquals(3, response.posiciones().get(0).misionesCumplidasEnPeriodo());
        assertEquals(2026, service.obtenerRankingMensual(2026, 5).anio());
    }

    @Test
    public void deberiaGenerarYPersistirRankingHistorico() {
        DonanteRepositoryImp donanteRepository = new DonanteRepositoryImp();
        RankingRepositoryImp rankingRepository = new RankingRepositoryImp();
        RankingServiceImp service = new RankingServiceImp(donanteRepository, rankingRepository);

        Donante primerDonante = crearDonante(1L, "Lucas", 4, 2026, 5, BigDecimal.TEN);
        Donante segundoDonante = crearDonante(2L, "Ana", 2, 2026, 4, BigDecimal.ONE);

        donanteRepository.save(primerDonante);
        donanteRepository.save(segundoDonante);

        RankingDonantesResponse response = service.generarRankingHistorico();

        assertEquals(2, response.posiciones().size());
        assertEquals("Lucas", response.posiciones().get(0).nombre());
        assertEquals(0, response.anio());
        assertEquals(0, response.mes());
        assertEquals(2, service.obtenerRankingHistorico().posiciones().get(1).misionesCumplidasEnPeriodo());
    }

    private Donante crearDonante(
            Long donanteId,
            String nombre,
            int misionesCompletadas,
            int anio,
            int mes,
            BigDecimal impacto
    ) {
        Donante donante = new Donante();
        donante.setDonanteId(donanteId);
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
