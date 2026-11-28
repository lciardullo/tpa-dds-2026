package ar.edu.utn.frba.schedulers;

import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.NecesidadJpaRepository;
import ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RenovacionNecesidadesScheduler {
    private final NecesidadJpaRepository necesidades;
    private final CoberturaNecesidadesService cobertura;

    public RenovacionNecesidadesScheduler(NecesidadJpaRepository necesidades, CoberturaNecesidadesService cobertura) {
        this.necesidades = necesidades;
        this.cobertura = cobertura;
    }

    @Scheduled(fixedDelayString = "${necesidades.renovacion.interval-ms:60000}")
    public void renovar() {
        var hoy = Necesidad.hoy();
        for (Long id : necesidades.buscarVencidas(hoy, PageRequest.of(0, 200))) cobertura.renovar(id, hoy);
    }
}
