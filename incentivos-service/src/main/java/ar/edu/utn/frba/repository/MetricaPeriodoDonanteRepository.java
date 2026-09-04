package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.domain.MetricaPeriodoDonante;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MetricaPeriodoDonanteRepository extends JpaRepository<MetricaPeriodoDonante, Long> {
  Optional<MetricaPeriodoDonante> findByDonante_IdAndPeriodo_AnioAndPeriodo_Mes(Long donanteId, int anio, int mes);
  List<MetricaPeriodoDonante> findByDonante_IdOrderByPeriodo_AnioDescPeriodo_MesDesc(Long donanteId);
}

