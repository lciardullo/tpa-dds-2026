package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.DonantePersona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface DonantePersonaJpaRepository extends JpaRepository<DonantePersona, Long> {
    Optional<DonantePersona> findByDonanteId(Long donanteId);
}
