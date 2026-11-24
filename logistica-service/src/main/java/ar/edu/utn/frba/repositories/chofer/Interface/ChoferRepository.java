package ar.edu.utn.frba.repositories.chofer.Interface;

import ar.edu.utn.frba.domain.chofer.Chofer;

import java.util.List;
import java.util.Optional;

public interface ChoferRepository {

    List<Chofer> findAll();

    List<Chofer> buscar(String buscar, int inicio, int limite);
    long contar(String buscar);

    Optional<Chofer> findById(Long id);

    Chofer save(Chofer chofer);

    void delete(Chofer chofer);
}
