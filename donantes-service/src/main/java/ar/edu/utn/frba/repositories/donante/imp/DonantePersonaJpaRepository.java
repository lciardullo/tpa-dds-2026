package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.DonantePersona;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface DonantePersonaJpaRepository extends JpaRepository<DonantePersona, Long> {
    java.util.List<DonantePersona> findByNumeroDocumentoIn(java.util.Collection<String> documentos);
    java.util.List<DonantePersona> findByDonanteIdIn(java.util.Collection<UUID> ids);
    java.util.List<DonantePersona> findTop10ByNumeroDocumentoStartingWithOrderByNumeroDocumentoAsc(String prefijo);
    Optional<DonantePersona> findByDonanteId(UUID donanteId);
    java.util.List<DonantePersona> findByNumeroDocumento(String dni);
}
