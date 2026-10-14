package ar.edu.utn.frba.event.outbox;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface IncentivosOutboxRepository extends JpaRepository<IncentivosOutboxEntry, Long> {
    List<IncentivosOutboxEntry> findTop50ByEnviadoFalseAndProximoIntentoLessThanEqualOrderByIdAsc(Instant ahora);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from IncentivosOutboxEntry e where e.id = :id")
    Optional<IncentivosOutboxEntry> buscarParaEnviar(@Param("id") Long id);
}
