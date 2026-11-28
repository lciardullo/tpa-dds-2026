package ar.edu.utn.frba.service.eventos;

import ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService;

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
    private final CoberturaNecesidadesService cobertura;
    private final IncentivosEntregaService incentivos;
    public EstadoLogisticaProcessor(DonacionRepository repository, NotificadorEstadosLogistica notificador,
            CoberturaNecesidadesService cobertura, IncentivosEntregaService incentivos) {
        this.repository = repository; this.notificador = notificador; this.cobertura = cobertura;
        this.incentivos = incentivos;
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
        }
        cobertura.actualizarRecepcion(segmento, e.estado(),
                e.ocurridoEn().atZone(ar.edu.utn.frba.domain.entidad.Necesidad.ZONA).toLocalDate());
        if ("En Depósito".equals(e.estado())) {
            segmento.liberarAsignacionEnDeposito();
        }
        incentivos.registrar(segmento, e.ocurridoEn().atZone(ar.edu.utn.frba.domain.entidad.Necesidad.ZONA).toLocalDateTime());
        segmento.setUltimaVersionLogistica(e.version());
        segmento.setUltimoEventoLogisticaId(e.eventoId());
        repository.saveSegmentadaIndividual(segmento);
    }
}
