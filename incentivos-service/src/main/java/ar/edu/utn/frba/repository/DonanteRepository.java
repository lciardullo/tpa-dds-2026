package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.domain.Donante;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository {

    Optional<Donante>
    findById(Long id);

    List<Donante> findAll();

    Donante save(Donante donante);
    void delete(Donante donante);
}
