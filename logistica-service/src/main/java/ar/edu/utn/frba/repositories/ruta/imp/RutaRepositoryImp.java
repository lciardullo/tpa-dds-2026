package ar.edu.utn.frba.repositories.ruta.imp;

import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.config.MongoSequenceService;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import dev.morphia.Datastore;
import dev.morphia.query.filters.Filters;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class RutaRepositoryImp implements RutaRepository {

    private final Datastore datastore;
    private final MongoSequenceService sequenceService;

    @Override
    public List<RutaPlanificada> findAllRutas() {
        return datastore.find(RutaPlanificada.class).iterator().toList();
    }

    @Override
    public Optional<RutaPlanificada> findRutaById(Long id) {
        return Optional.ofNullable(datastore.find(RutaPlanificada.class).filter(Filters.eq("_id", id)).first());
    }

    @Override
    public RutaPlanificada saveRuta(RutaPlanificada rutaPlanificada) {
        if (rutaPlanificada.getId() == null) {
            rutaPlanificada.setId(sequenceService.next("rutas_planificadas"));
        }
        persistirEntregas(rutaPlanificada.getEntregas());
        datastore.save(rutaPlanificada);
        return rutaPlanificada;
    }

    @Override
    public void deleteRuta(RutaPlanificada rutaPlanificada) {
        datastore.delete(rutaPlanificada);
    }

    @Override
    public boolean existsRutaByCamionId(Long camionId) {
        return findAllRutas().stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getCamion() != null && rutaPlanificada.getCamion().getId().equals(camionId));
    }

    @Override
    public boolean existsRutaByChoferId(Long choferId) {
        return findAllRutas().stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getChofer() != null && rutaPlanificada.getChofer().getId().equals(choferId));
    }

    @Override
    public boolean existsRutaActivaByCamionId(Long camionId) {
        return findAllRutas().stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getCamion() != null &&
                        rutaPlanificada.getCamion().getId().equals(camionId) &&
                        rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)
        );
    }

    @Override
    public boolean existsRutaActivaByChoferId(Long choferId) {
        return findAllRutas().stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getChofer() != null &&
                        rutaPlanificada.getChofer().getId().equals(choferId) &&
                        rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)
        );
    }

    private void persistirEntregas(List<Entrega> entregas) {
        if (entregas == null) {
            return;
        }

        entregas.forEach(entrega -> {
            if (entrega.getId() == null) {
                entrega.setId(sequenceService.next("entregas"));
            }
            datastore.save(entrega);
        });
    }
}
