package ar.edu.utn.frba.repositories.donante.Interface;

import ar.edu.utn.frba.domain.donante.Donante;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DonanteRepository {
    List<Donante> findAll();

    Optional<Donante> findById(UUID id);
    Optional<Donante> bloquearPorId(UUID id);

    List<Donante> findByEmail(String email);
    List<Donante> findByEmails(java.util.Collection<String> emails);

    record NombrePersona(UUID id, String nombre) {}

    List<NombrePersona> nombresPersonas(List<UUID> ids);

    Donante save(Donante donante);

    void delete(Donante donante);
}
