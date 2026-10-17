package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.Donante;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface DonanteJpaRepository extends JpaRepository<Donante, Long> {
  Optional<Donante> findByDonanteId(UUID donanteId);
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select d from Donante d where d.donanteId = :id")
  Optional<Donante> buscarParaActualizar(@Param("id") UUID donanteId);
}
