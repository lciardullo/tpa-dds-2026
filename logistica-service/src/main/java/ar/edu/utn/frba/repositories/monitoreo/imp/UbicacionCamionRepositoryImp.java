package ar.edu.utn.frba.repositories.monitoreo.imp;

import ar.edu.utn.frba.domain.monitoreo.UbicacionCamion;
import ar.edu.utn.frba.config.MongoSequenceService;
import ar.edu.utn.frba.repositories.monitoreo.Interface.UbicacionCamionRepository;
import dev.morphia.Datastore;
import dev.morphia.query.Sort;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UbicacionCamionRepositoryImp implements UbicacionCamionRepository {

    private final Datastore datastore;
    private final MongoSequenceService sequenceService;

    @Override
    public UbicacionCamion save(UbicacionCamion ubicacionCamion) {
        if (ubicacionCamion.getId() == null) {
            ubicacionCamion.setId(sequenceService.next("ubicaciones_camion"));
        }
        datastore.save(ubicacionCamion);
        return ubicacionCamion;
    }

    @Override
    public List<UbicacionCamion> findAll() {
        return datastore.find(UbicacionCamion.class).iterator().toList();
    }

    @Override
    public List<UbicacionCamion> findByCamionId(Long camionId) {
        return datastore.find(UbicacionCamion.class)
                .filter(Filters.eq("camionId", camionId))
                .iterator().toList();
    }

    @Override
    public Optional<UbicacionCamion> findUltimaByCamionId(Long camionId) {
        return Optional.ofNullable(datastore.find(
                        UbicacionCamion.class,
                        new dev.morphia.query.FindOptions().sort(Sort.descending("fechaHoraReporte"), Sort.descending("fechaHoraRecepcion"))
                )
                .filter(Filters.eq("camionId", camionId))
                .first());
    }
}
