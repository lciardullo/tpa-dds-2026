package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.Donante;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonanteJpaRepository extends JpaRepository<Donante, Long> {
  Optional<Donante> findByDonanteId(UUID donanteId);
}
