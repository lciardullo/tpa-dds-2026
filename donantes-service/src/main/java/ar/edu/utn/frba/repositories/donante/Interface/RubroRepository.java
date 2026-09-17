package ar.edu.utn.frba.repositories.donante.Interface;

import ar.edu.utn.frba.domain.donante.Rubro;

import java.util.List;
import java.util.Optional;

public interface RubroRepository {
    List<Rubro> findAll();
    Optional<Rubro> findById(Long id);
    Rubro save(Rubro rubro);
}
