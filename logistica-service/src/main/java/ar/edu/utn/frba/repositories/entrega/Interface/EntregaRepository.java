package ar.edu.utn.frba.repositories.entrega.Interface;

import ar.edu.utn.frba.domain.entrega.Entrega;

import java.util.List;
import java.util.Optional;

public interface EntregaRepository {

    List<Entrega> findAll();

    Optional<Entrega> findById(Long id);

    Optional<Entrega> findByIdDonacion(String idDonacion);

    Entrega save(Entrega entrega);

    void delete(Entrega entrega);
}
