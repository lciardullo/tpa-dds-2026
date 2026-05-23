package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.domain.Donante;

import java.util.Optional;

public interface DonanteRepository {

    Optional<Donante>
    findById(Long id);

    Donante save(Donante donante);
    void delete(Donante donante);
}
