package ar.edu.utn.frba.repositories.donante.Interface;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DonantePersonaRepository {
    List<DonantePersona> findAll();

    Optional<DonantePersona> findByDonanteId(UUID id);

    DonantePersona save(DonantePersona donante);

    void delete(DonantePersona donante);
}
