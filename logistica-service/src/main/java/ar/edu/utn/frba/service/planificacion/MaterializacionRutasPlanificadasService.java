package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.client.donaciones.DonacionesClient;
import ar.edu.utn.frba.client.donaciones.DonacionesClient.BienDonadoAsignadoResponse;
import ar.edu.utn.frba.client.donaciones.DonacionesClient.DonacionAsignadaResponse;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.resultadoPlanificacion.ResultadoPlanificacion;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MaterializacionRutasPlanificadasService {

    private final RutaRepository rutaRepository;
    private final ChoferRepository choferRepository;
    private final DonacionesClient donacionesClient;
    private final GeneradorIdSecuencial generadorIdEntrega = new GeneradorIdSecuencial();

    public MaterializacionRutasPlanificadasService(RutaRepository rutaRepository,
                                                   ChoferRepository choferRepository,
                                                   DonacionesClient donacionesClient) {
        this.rutaRepository = rutaRepository;
        this.choferRepository = choferRepository;
        this.donacionesClient = donacionesClient;
    }

    public void materializar(ResultadoPlanificacion resultadoPlanificacion) {
        if (resultadoPlanificacion == null || resultadoPlanificacion.getRutasPlanificadas().isEmpty()) {
            return;
        }

        Map<Long, DonacionAsignadaResponse> donacionesAsignadas = donacionesClient.obtenerDonacionesAsignadas().stream()
                .collect(Collectors.toMap(DonacionAsignadaResponse::id, Function.identity()));

        List<Chofer> choferesDisponibles = choferRepository.findAll().stream()
                .filter(Chofer::isActivo)
                .filter(chofer -> !rutaRepository.existsRutaActivaByChoferId(chofer.getId()))
                .toList();

        Set<Long> choferesReservados = new HashSet<>();

        for (RutaPlanificada rutaPlanificada : resultadoPlanificacion.getRutasPlanificadas()) {
            RutaPlanificada rutaMaterializada = new RutaPlanificada();
            rutaMaterializada.setDescripcion(rutaPlanificada.getDescripcion());
            rutaMaterializada.setCamionId(rutaPlanificada.getCamionId());
            rutaMaterializada.setChoferId(seleccionarChoferDisponible(choferesDisponibles, choferesReservados));
            rutaMaterializada.setEntregas(materializarEntregas(rutaPlanificada.getEntregas(), donacionesAsignadas));
            rutaMaterializada.validarConsistencia();
            rutaRepository.saveRuta(rutaMaterializada);
        }
    }

    private Long seleccionarChoferDisponible(List<Chofer> choferesDisponibles, Set<Long> choferesReservados) {
        return choferesDisponibles.stream()
                .map(Chofer::getId)
                .filter(id -> !choferesReservados.contains(id))
                .findFirst()
                .map(id -> {
                    choferesReservados.add(id);
                    return id;
                })
                .orElseThrow(() -> new BusinessException("No hay choferes disponibles para materializar las rutas planificadas"));
    }

    private List<Entrega> materializarEntregas(List<Entrega> entregasPlanificadas,
                                               Map<Long, DonacionAsignadaResponse> donacionesAsignadas) {
        return entregasPlanificadas.stream()
                .map(entregaPlanificada -> materializarEntrega(entregaPlanificada, donacionesAsignadas))
                .toList();
    }

    private Entrega materializarEntrega(Entrega entregaPlanificada,
                                        Map<Long, DonacionAsignadaResponse> donacionesAsignadas) {
        DonacionAsignadaResponse donacionAsignada = donacionesAsignadas.get(entregaPlanificada.getId());
        if (donacionAsignada == null) {
            throw new BusinessException("No se encontro la donacion segmentada " + entregaPlanificada.getId() + " para materializar la ruta");
        }

        BienDonadoAsignadoResponse bienDonado = donacionAsignada.bienDonado();
        return new Entrega(
                generadorIdEntrega.siguiente(),
                donacionAsignada.idEntidadBeneficiaria().toString(),
                donacionAsignada.idDonacion().toString(),
                toDireccion(donacionAsignada),
                inferirPesoKg(bienDonado),
                inferirVolumenM3(bienDonado),
                EstadoEntrega.PENDIENTE,
                null,
                null,
                false
        );
    }

    private Direccion toDireccion(DonacionAsignadaResponse donacionAsignada) {
        return new Direccion(
                donacionAsignada.direccionEntidad().calle(),
                donacionAsignada.direccionEntidad().numero(),
                donacionAsignada.direccionEntidad().ciudad(),
                donacionAsignada.direccionEntidad().provincia(),
                0d,
                0d
        );
    }

    private double inferirPesoKg(BienDonadoAsignadoResponse bienDonado) {
        if (bienDonado == null || bienDonado.cantidad() == null || bienDonado.unidad() == null) {
            return 0;
        }
        return "KG".equalsIgnoreCase(bienDonado.unidad())
                ? bienDonado.cantidad().doubleValue()
                : 0;
    }

    private double inferirVolumenM3(BienDonadoAsignadoResponse bienDonado) {
        if (bienDonado == null || bienDonado.cantidad() == null || bienDonado.unidad() == null) {
            return 0;
        }
        if ("LITRO".equalsIgnoreCase(bienDonado.unidad())) {
            return bienDonado.cantidad().doubleValue() / 1000d;
        }
        return 0;
    }
}
