package ar.edu.utn.frba.service.eventos;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class IncentivosEntregaService {
    private final IncentivosAdapter incentivos;

    public IncentivosEntregaService(IncentivosAdapter incentivos) {
        this.incentivos = incentivos;
    }

    // El segmento está bloqueado; su marca se confirma junto al evento durable en la transacción llamante.
    public void registrar(DonacionSegmentada segmento, LocalDateTime fecha) {
        if (!"Entregada".equals(segmento.getEstadoActual().getNombre())
                || Boolean.TRUE.equals(segmento.getEntregaIncentivada()) || segmento.getEntidadBeneficiaria() == null) return;
        incentivos.procesarDonacion(segmento.getId(), segmento.getIdDonante(), segmento.getEntidadBeneficiaria().getId(),
                segmento.getSubCategoria().getCategoria().getNombre(), segmento.getBienesDonados().size(),
                segmento.getCantidadTotal(), "RECIBIDA_EXITOSAMENTE", fecha);
        segmento.setEntregaIncentivada(true);
    }
}
