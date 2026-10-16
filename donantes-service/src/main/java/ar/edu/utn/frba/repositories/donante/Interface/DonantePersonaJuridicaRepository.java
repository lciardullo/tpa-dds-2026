package ar.edu.utn.frba.repositories.donante.Interface;

import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DonantePersonaJuridicaRepository {
    List<DonantePersonaJuridica> findAll();
    List<DonantePersonaJuridica> buscarPorRazonSocial(String prefijo);

    Optional<DonantePersonaJuridica> findByDonanteId(UUID id);
    List<DonantePersonaJuridica> findByDonanteIds(java.util.Collection<UUID> ids);

    DonantePersonaJuridica save(DonantePersonaJuridica donante);

    void delete(DonantePersonaJuridica donante);
}
