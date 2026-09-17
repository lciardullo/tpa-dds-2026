package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.RankingDonantes;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RankingJpaRepository extends JpaRepository<RankingDonantes, Long> {
  Optional<RankingDonantes> findTopByPeriodo_AnioAndPeriodo_MesOrderByGeneradoEnDesc(int anio, int mes);
}

