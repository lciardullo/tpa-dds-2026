package ar.edu.utn.frba.repositories.chofer.imp;

import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.config.MongoSequenceService;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import dev.morphia.Datastore;
import dev.morphia.query.Query;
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
    public List<Chofer> buscar(String buscar, int inicio, int limite) {
        return consulta(buscar).iterator(new dev.morphia.query.FindOptions()
                .skip(inicio).limit(limite).sort(dev.morphia.query.Sort.descending("_id"))).toList();
    }

    @Override
    public long contar(String buscar) {
        return consulta(buscar).count();
    }

    private Query<Chofer> consulta(String buscar) {
        var consulta = datastore.find(Chofer.class);
        if (!buscar.isBlank()) {
            var condiciones = java.util.Arrays.stream(buscar.strip().split("\\s+"))
                    .map(palabra -> java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(palabra),
                            java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.UNICODE_CASE))
                    .map(patron -> Filters.or(Filters.regex("nombre", patron),
                            Filters.regex("apellido", patron), Filters.regex("dni", patron)))
                    .toArray(dev.morphia.query.filters.Filter[]::new);
            consulta.filter(Filters.and(condiciones));
        }
        return consulta;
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
