package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface DonantePersonaJuridicaJpaRepository extends JpaRepository<DonantePersonaJuridica, Long> {
    Optional<DonantePersonaJuridica> findByDonanteId(Long donanteId);
}
