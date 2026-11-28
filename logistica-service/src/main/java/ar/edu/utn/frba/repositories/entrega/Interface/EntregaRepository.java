package ar.edu.utn.frba.repositories.entrega.Interface;

import ar.edu.utn.frba.domain.entrega.Entrega;

import java.util.List;
import java.util.Optional;

public interface EntregaRepository {

    List<Entrega> findAll();

    List<Entrega> findPorSegmentos(List<String> segmentos);

    Optional<Entrega> findById(Long id);

    Optional<Entrega> findByIdDonacionSegmentada(String idDonacionSegmentada);

    Entrega save(Entrega entrega);

    void delete(Entrega entrega);
}
