package ar.edu.utn.frba.repositories.camion.Interface;

import ar.edu.utn.frba.domain.camion.Camion;

import java.util.List;
import java.util.Optional;

public interface CamionRepository {

    List<Camion> findAll();

    Optional<Camion> findById(Long id);

    Camion save(Camion camion);

    void delete(Camion camion);
}
