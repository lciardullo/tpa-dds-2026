package ar.edu.utn.frba.repositories.camion.imp;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.config.MongoSequenceService;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CamionRepositoryImp implements CamionRepository {

    private final Datastore datastore;
    private final MongoSequenceService sequenceService;

    @Override
    public List<Camion> findAll() {
        return datastore.find(Camion.class).iterator().toList();
    }

    @Override
    public Optional<Camion> findById(Long id) {
        return Optional.ofNullable(
                datastore.find(Camion.class)
                        .filter(Filters.eq("_id", id))
                        .first()
        );
    }

    @Override
    public Camion save(Camion camion) {
        if (camion.getId() == null) {
            camion.setId(sequenceService.next("camiones"));
        }
        datastore.save(camion);
        return camion;
    }

    @Override
    public void delete(Camion camion) {
        datastore.delete(camion);
    }
}
