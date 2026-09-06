package ar.edu.utn.frba.repositories.chofer.imp;

import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.config.MongoSequenceService;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ChoferRepositoryImp implements ChoferRepository {

    private final Datastore datastore;
    private final MongoSequenceService sequenceService;

    @Override
    public List<Chofer> findAll() {
        return datastore.find(Chofer.class).iterator().toList();
    }

    @Override
    public Optional<Chofer> findById(Long id) {
        return Optional.ofNullable(datastore.find(Chofer.class).filter(Filters.eq("_id", id)).first());
    }

    @Override
    public Chofer save(Chofer chofer) {
        if (chofer.getId() == null) {
            chofer.setId(sequenceService.next("choferes"));
        }
        datastore.save(chofer);
        return chofer;
    }

    @Override
    public void delete(Chofer chofer) {
        datastore.delete(chofer);
    }
}
