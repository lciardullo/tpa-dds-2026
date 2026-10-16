package ar.edu.utn.frba.repositories.donante.Interface;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DonantePersonaRepository {
    List<DonantePersona> findAll();
    List<DonantePersona> buscarPorDni(String prefijo);

    Optional<DonantePersona> findByDonanteId(UUID id);

    java.util.List<DonantePersona> findByNumeroDocumento(String dni);
    List<DonantePersona> findByDocumentos(java.util.Collection<String> documentos);
    List<DonantePersona> findByDonanteIds(java.util.Collection<UUID> ids);

    DonantePersona save(DonantePersona donante);

    void delete(DonantePersona donante);
}
