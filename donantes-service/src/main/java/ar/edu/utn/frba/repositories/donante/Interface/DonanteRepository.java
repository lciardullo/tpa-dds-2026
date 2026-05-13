package ar.edu.utn.frba.repositories.donante.Interface;

import ar.edu.utn.frba.domain.donante.Donante;

import java.util.List;
import java.util.Optional;

public interface DonanteRepository {
    List<Donante> findAll();

    Optional<Donante> findById(Long id);

    Donante save(Donante donante);

    void delete(Donante donante);
}
