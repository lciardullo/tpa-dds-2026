package ar.edu.utn.frba.service.eventos;

import ar.edu.utn.frba.event.IncentivosEvent;
import ar.edu.utn.frba.event.EventoIncentivosProcesado;
import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.enumeracion.EstadoDonacion;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.repository.imp.EventoIncentivosProcesadoRepository;
import ar.edu.utn.frba.service.Donante.DonanteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IncentivosEventProcessor {
    private final EventoIncentivosProcesadoRepository eventos;
    private final DonanteJpaRepository donantes;
    private final DonanteService servicio;
    public IncentivosEventProcessor(EventoIncentivosProcesadoRepository eventos, DonanteJpaRepository donantes,
            DonanteService servicio) {
        this.eventos = eventos; this.donantes = donantes; this.servicio = servicio;
    }
    @Transactional
    public void procesar(IncentivosEvent evento) {
        validar(evento);
        if (eventos.existsById(evento.eventoId())) return;
        // La marca y los cambios de negocio se confirman o revierten en la misma transacción.
        eventos.saveAndFlush(new EventoIncentivosProcesado(evento.eventoId(), evento.donanteId()));
        var existente = donantes.buscarParaActualizar(evento.donanteId());
        if (existente.isEmpty() || existente.get().getUltimaVersionPerfil() < evento.versionPerfil()) {
            servicio.sincronizarPerfil(evento.donanteId(), evento.nombre(),
                    TipoDonante.valueOf(evento.tipoDonante()), evento.medioPreferido());
            var perfil = donantes.findByDonanteId(evento.donanteId()).orElseThrow();
            perfil.setUltimaVersionPerfil(evento.versionPerfil());
            donantes.save(perfil);
        }
        if ("DONACION".equals(evento.tipo())) {
            var donacion = new DonacionProcesada();
            donacion.setDonanteId(evento.donanteId());
            donacion.setDonacionId(evento.donacionId());
            donacion.setOrganizacionId(evento.organizacionId());
            donacion.setCategoriaDonacion(evento.categoriaDonacion());
            donacion.setCantidadBienes(evento.cantidadBienes());
            donacion.setValorEstimado(evento.valorEstimado());
            donacion.setEstado(EstadoDonacion.valueOf(evento.estado()));
            donacion.setFechaDonacion(evento.fechaDonacion());
            servicio.procesarDonacion(donacion);
        }
    }
    private void validar(IncentivosEvent e) {
        if (e == null || e.eventoId() == null || e.donanteId() == null || e.versionPerfil() <= 0
                || e.nombre() == null || e.nombre().isBlank() || e.tipoDonante() == null || e.medioPreferido() == null
                || !("PERFIL".equals(e.tipo()) || "DONACION".equals(e.tipo()))) {
            throw new IllegalArgumentException("Evento de incentivos incompleto o tipo desconocido");
        }
        TipoDonante.valueOf(e.tipoDonante());
        if ("DONACION".equals(e.tipo())) {
            if (e.donacionId() == null || e.cantidadBienes() == null || e.cantidadBienes() <= 0
                    || e.valorEstimado() == null || e.valorEstimado().signum() < 0
                    || e.fechaDonacion() == null || e.estado() == null) {
                throw new IllegalArgumentException("Evento de donación incompleto");
            }
            EstadoDonacion.valueOf(e.estado());
        }
    }
}
