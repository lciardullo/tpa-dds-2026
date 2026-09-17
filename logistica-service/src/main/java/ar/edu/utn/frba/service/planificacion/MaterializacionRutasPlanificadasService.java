package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class MaterializacionRutasPlanificadasService {

    private final RutaRepository rutaRepository;
    private final ChoferRepository choferRepository;
    private final DonacionesAdapter donacionesAdapter;

    public MaterializacionRutasPlanificadasService(RutaRepository rutaRepository,
                                                   ChoferRepository choferRepository,
                                                   DonacionesAdapter donacionesAdapter) {
        this.rutaRepository = rutaRepository;
        this.choferRepository = choferRepository;
        this.donacionesAdapter = donacionesAdapter;
    }

    public void materializar(List<RutaPlanificada> rutasPlanificadas) {
        if (rutasPlanificadas == null || rutasPlanificadas.isEmpty()) {
            return;
        }

        List<Chofer> choferesDisponibles = choferRepository.findAll().stream()
                .filter(Chofer::isActivo)
                .filter(chofer -> !rutaRepository.existsRutaActivaByChoferId(chofer.getId()))
                .toList();

        Set<Long> choferesReservados = new HashSet<>();

        for (RutaPlanificada rutaPlanificada : rutasPlanificadas) {
            rutaPlanificada.setChofer(seleccionarChoferDisponible(choferesDisponibles, choferesReservados));
            rutaPlanificada.validarConsistencia();
            rutaPlanificada.getEntregas().forEach(entrega ->
                    donacionesAdapter.marcarListaParaEntregar(parseId(entrega.getIdDonacionSegmentada(), "donacion segmentada"))
            );
            rutaRepository.saveRuta(rutaPlanificada);
        }
    }

    private Chofer seleccionarChoferDisponible(List<Chofer> choferesDisponibles, Set<Long> choferesReservados) {
        return choferesDisponibles.stream()
                .filter(chofer -> !choferesReservados.contains(chofer.getId()))
                .findFirst()
                .map(chofer -> {
                    choferesReservados.add(chofer.getId());
                    return chofer;
                })
                .orElseThrow(() -> new BusinessException("No hay choferes disponibles para materializar las rutas planificadas"));
    }

    private Long parseId(String rawId, String tipo) {
        try {
            return Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            throw new BusinessException("El id de " + tipo + " no es valido");
        }
    }
}
