package ar.edu.utn.frba.repositories.entrega.imp;

import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.config.MongoSequenceService;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class EntregaRepositoryImp implements EntregaRepository {

    private final Datastore datastore;
    private final MongoSequenceService sequenceService;

    @Override
    public List<Entrega> findAll() {
        return datastore.find(Entrega.class).iterator().toList();
    }

    @Override
    public Optional<Entrega> findById(Long id) {
        return Optional.ofNullable(datastore.find(Entrega.class).filter(Filters.eq("_id", id)).first());
    }

    @Override
    public Optional<Entrega> findByIdDonacionSegmentada(String idDonacionSegmentada) {
        return Optional.ofNullable(datastore.find(Entrega.class)
                .filter(Filters.eq("idDonacionSegmentada", idDonacionSegmentada))
                .first());
    }

    @Override
    public Entrega save(Entrega entrega) {
        if (entrega.getId() == null) {
            entrega.setId(sequenceService.next("entregas"));
        }
        datastore.save(entrega);
        return entrega;
    }

    @Override
    public void delete(Entrega entrega) {
        datastore.delete(entrega);
    }
}
