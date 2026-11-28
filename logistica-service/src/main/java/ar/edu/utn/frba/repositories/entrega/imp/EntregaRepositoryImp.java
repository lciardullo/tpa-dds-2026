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
    public List<Entrega> findPorSegmentos(List<String> segmentos) {
        if (segmentos.isEmpty()) return List.of();
        return datastore.find(Entrega.class).filter(Filters.in("idDonacionSegmentada", segmentos))
                .iterator(new dev.morphia.query.FindOptions().sort(dev.morphia.query.Sort.descending("_id"))).toList();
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
        if (entrega.getId() == null && entrega.getIdDonacionSegmentada() != null) {
            findByIdDonacionSegmentada(entrega.getIdDonacionSegmentada()).ifPresent(anterior -> {
                if (anterior.getEstado() != ar.edu.utn.frba.domain.enumeracion.EstadoEntrega.PENDIENTE)
                    throw new ar.edu.utn.frba.exceptions.BusinessException("El segmento ya tiene una entrega que no está pendiente");
                entrega.setId(anterior.getId());
                entrega.setRevision(anterior.getRevision());
                var pendientes = new java.util.ArrayList<>(anterior.getEstadosPendientes());
                pendientes.addAll(entrega.getEstadosPendientes());
                entrega.setEstadosPendientes(pendientes);
            });
        }
        if (entrega.getId() == null) {
            entrega.setId(sequenceService.next("entregas"));
        }
        entrega.getEstadosPendientes().stream().filter(e -> e.getVersion() == 0).forEach(e ->
                e.setVersion(sequenceService.next("estado-segmento-" + e.getSegmentoId())));
        entrega.getEstadosPendientes().stream().filter(e -> e.getTraceParent() == null).forEach(e ->
                e.setTraceParent(ar.edu.utn.frba.observability.TraceContext.capture()));
        datastore.save(entrega);
        return entrega;
    }

    @Override
    public void delete(Entrega entrega) {
        if (!entrega.getEstadosPendientes().isEmpty())
            throw new ar.edu.utn.frba.exceptions.BusinessException("La entrega tiene estados pendientes de sincronizar");
        long borradas = datastore.getDatabase().getCollection("entregas").deleteOne(
                com.mongodb.client.model.Filters.and(com.mongodb.client.model.Filters.eq("_id", entrega.getId()),
                        com.mongodb.client.model.Filters.eq("revision", entrega.getRevision()),
                        com.mongodb.client.model.Filters.exists("estadosPendientes.0", false))).getDeletedCount();
        if (borradas != 1) throw new ar.edu.utn.frba.exceptions.BusinessException("La entrega cambió; recargá antes de eliminarla");
    }
}
