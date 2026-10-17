package ar.edu.utn.frba.event.outbox;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.DonacionProcesadaRequest;
import ar.edu.utn.frba.domain.adapter.adapterIncentivos.DonantePerfilSyncRequest;
import ar.edu.utn.frba.event.IncentivosEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class IncentivosOutboxStore implements IncentivosEventStore {
    private final IncentivosOutboxRepository repository;
    private final ObjectMapper mapper;
    public IncentivosOutboxStore(IncentivosOutboxRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }
    public void guardarPerfil(DonantePerfilSyncRequest perfil) { guardar(perfil, null); }
    public void guardarDonacion(DonantePerfilSyncRequest perfil, DonacionProcesadaRequest donacion) { guardar(perfil, donacion); }

    private void guardar(DonantePerfilSyncRequest perfil, DonacionProcesadaRequest donacion) {
        // IDENTITY asigna el id al insertar; no hace falta forzar el flush de todo el lote.
        var entry = repository.save(new IncentivosOutboxEntry(donacion == null ? "PERFIL" : "DONACION"));
        var evento = new IncentivosEvent(entry.getEventoId(), entry.getId(), entry.getTipo(),
                perfil.donanteId(), perfil.nombre(), perfil.tipoDonante(), perfil.medioPreferido(),
                donacion == null ? null : donacion.donacionId(), donacion == null ? null : donacion.organizacionId(),
                donacion == null ? null : donacion.categoriaDonacion(), donacion == null ? null : donacion.cantidadBienes(),
                donacion == null ? null : donacion.valorEstimado(), donacion == null ? null : donacion.estado(),
                donacion == null ? null : donacion.fechaDonacion());
        entry.setPayload(mapper.writeValueAsString(evento));
        repository.save(entry);
    }
}
