package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface DonantePersonaJuridicaJpaRepository extends JpaRepository<DonantePersonaJuridica, Long> {
    java.util.List<DonantePersonaJuridica> findByDonanteIdIn(java.util.Collection<UUID> ids);
    java.util.List<DonantePersonaJuridica> findTop10ByRazonSocialStartingWithIgnoreCaseOrderByRazonSocialAsc(String prefijo);
    Optional<DonantePersonaJuridica> findByDonanteId(UUID donanteId);
}
