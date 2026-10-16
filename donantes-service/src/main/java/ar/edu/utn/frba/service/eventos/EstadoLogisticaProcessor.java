package ar.edu.utn.frba.service.eventos;

import ar.edu.utn.frba.event.EstadoDonacionEvent;
import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Set;
import java.util.UUID;

@Service
public class EstadoLogisticaProcessor {
    private static final Set<String> ESTADOS = Set.of("Lista Para Entregar", "En Traslado", "Entregada", "Entrega Fallida", "Asignada", "En Revisión", "En Depósito");
    private final DonacionRepository repository;
    private final NotificadorEstadosLogistica notificador;
    public EstadoLogisticaProcessor(DonacionRepository repository, NotificadorEstadosLogistica notificador) {
        this.repository = repository; this.notificador = notificador;
    }

    @Transactional
    public void procesar(EstadoDonacionEvent e) {
        if (e == null || e.eventoId() == null || e.segmentoId() == null || e.segmentoId() <= 0 || e.version() <= 0
                || e.estado() == null || !ESTADOS.contains(e.estado()) || e.ocurridoEn() == null)
            throw new IllegalArgumentException("Evento de estado inválido");
        UUID.fromString(e.eventoId());
        var segmento = repository.findSegmentadaParaActualizar(e.segmentoId())
                .orElseThrow(() -> new ResourceNotFoundException("No existe el segmento " + e.segmentoId()));
        long ultima = segmento.getUltimaVersionLogistica() == null ? 0 : segmento.getUltimaVersionLogistica();
        if (e.version() < ultima) return;
        if (e.version() == ultima) {
            if (!e.eventoId().equals(segmento.getUltimoEventoLogisticaId()))
                throw new IllegalArgumentException("La versión ya corresponde a otro evento");
            return;
        }
        var actual = segmento.getEstadoActual();
        if (actual == null || !actual.getNombre().equals(e.estado())) {
            segmento.transicionarA(EstadoDonacion.desdeNombre(e.estado()), e.detalleNotificacion());
            notificador.registrar(segmento, e);
            if ("En Depósito".equals(e.estado())) {
                segmento.asociarAEntidadBeneficiaria(null);
                segmento.setListaCandidatos(java.util.List.of());
            }
        }
        segmento.setUltimaVersionLogistica(e.version());
        segmento.setUltimoEventoLogisticaId(e.eventoId());
        repository.saveSegmentadaIndividual(segmento);
    }
}
