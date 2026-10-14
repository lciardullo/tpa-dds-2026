package ar.edu.utn.frba.domain.adapter.adapterIncentivos;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import org.springframework.stereotype.Component;
import ar.edu.utn.frba.event.outbox.IncentivosEventStore;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class IncentivosServiceAdapter implements IncentivosAdapter {

    private final IncentivosEventStore eventStore;
    private final DonanteRepository donanteRepository;

    public IncentivosServiceAdapter(IncentivosEventStore eventStore, DonanteRepository donanteRepository) {
        this.eventStore = eventStore;
        this.donanteRepository = donanteRepository;
    }

    @Override
    public void sincronizarDonante(UUID donanteId, String nombre, String tipoDonante, MedioContacto medioPreferido) {
        eventStore.guardarPerfil(new DonantePerfilSyncRequest(
                donanteId,
                nombre,
                tipoDonante,
                medioPreferido
        ));
    }

    @Override
    public void procesarDonacion(Long donacionId,
                                 UUID donanteId,
                                 Long organizacionId,
                                 String categoriaDonacion,
                                 int cantidadBienes,
                                 BigDecimal valorEstimado,
                                 String estado,
                                 LocalDateTime fechaDonacion) {
        var donante = donanteRepository.findById(donanteId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el donante para publicar incentivos"));
        var perfil = new DonantePerfilSyncRequest(donanteId, donante.getNombre(),
                donante.getTipoDonante() == TipoDonante.PERSONA ? "PERSONA_HUMANA" : "PERSONA_JURIDICA",
                donante.getMedioPreferido());
        eventStore.guardarDonacion(perfil, new DonacionProcesadaRequest(
                donacionId,
                donanteId,
                organizacionId,
                categoriaDonacion,
                cantidadBienes,
                valorEstimado,
                estado,
                fechaDonacion
        ));
    }
}
