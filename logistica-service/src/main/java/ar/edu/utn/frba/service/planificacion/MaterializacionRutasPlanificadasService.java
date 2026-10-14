package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MaterializacionRutasPlanificadasService {

    private static final Logger log = LoggerFactory.getLogger(MaterializacionRutasPlanificadasService.class);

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

    public List<RutaPlanificada> materializar(List<RutaPlanificada> rutasPlanificadas) {
        if (rutasPlanificadas == null || rutasPlanificadas.isEmpty()) {
            return List.of();
        }

        Set<Long> choferesReservados = new HashSet<>();
        List<RutaPlanificada> rutasMaterializadas = new ArrayList<>();

        for (RutaPlanificada rutaPlanificada : rutasPlanificadas) {
            // El resultado externo puede haber quedado obsoleto mientras se calculaba la ruta.
            Set<Long> segmentosAsignados = donacionesAdapter.obtenerDonacionesAsignadas().stream()
                    .map(donacion -> donacion.idDonacionSegmentada())
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Set<String> segmentosEnOtrasRutas = segmentosEnRutasVigentes();
            List<Entrega> entregasValidas = rutaPlanificada.getEntregas().stream()
                    .filter(entrega -> entrega.getEstado() == EstadoEntrega.PENDIENTE)
                    .filter(entrega -> segmentosAsignados.contains(
                            parseId(entrega.getIdDonacionSegmentada(), "donacion segmentada")))
                    .filter(entrega -> !segmentosEnOtrasRutas.contains(entrega.getIdDonacionSegmentada()))
                    .toList();
            rutaPlanificada.setEntregas(new ArrayList<>(entregasValidas));
            if (entregasValidas.isEmpty()) {
                log.info("Ruta descartada: ninguna entrega sigue disponible para planificar");
                continue;
            }

            List<Chofer> choferesDisponibles = choferRepository.findAll().stream()
                    .filter(Chofer::isActivo)
                    .filter(chofer -> !rutaRepository.existsRutaActivaByChoferId(chofer.getId()))
                    .toList();
            rutaPlanificada.setChofer(seleccionarChoferDisponible(choferesDisponibles, choferesReservados));
            rutaPlanificada.validarConsistencia();
            rutaPlanificada.getEntregas().forEach(entrega ->
                    donacionesAdapter.marcarListaParaEntregar(parseId(entrega.getIdDonacionSegmentada(), "donacion segmentada"))
            );
            rutaRepository.saveRuta(rutaPlanificada);
            rutasMaterializadas.add(rutaPlanificada);
        }
        return List.copyOf(rutasMaterializadas);
    }

    private Set<String> segmentosEnRutasVigentes() {
        return rutaRepository.findAllRutas().stream()
                .filter(ruta -> ruta.getEstado() == EstadoRuta.PENDIENTE || ruta.getEstado() == EstadoRuta.EN_CURSO)
                .flatMap(ruta -> ruta.getEntregas().stream())
                .filter(entrega -> entrega.getEstado() == EstadoEntrega.PENDIENTE
                        || entrega.getEstado() == EstadoEntrega.EN_RUTA)
                .map(Entrega::getIdDonacionSegmentada)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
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
