package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.client.donaciones.DonacionesClient.BienDonadoAsignadoResponse;
import ar.edu.utn.frba.client.donaciones.DonacionesClient;
import ar.edu.utn.frba.client.donaciones.DonacionesClient.DonacionAsignadaResponse;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanificacionDataProviderImpl implements PlanificacionDataProvider {

    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;
    private final DonacionesClient donacionesClient;

    public PlanificacionDataProviderImpl(CamionRepository camionRepository,
                                         RutaRepository rutaRepository,
                                         DonacionesClient donacionesClient) {
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
        this.donacionesClient = donacionesClient;
    }

    @Override
    public List<Entrega> obtenerDonacionesAsignadasParaPlanificar() {
        List<DonacionAsignadaResponse> donaciones = donacionesClient.obtenerDonacionesAsignadas();

        return donaciones.stream()
                .map(this::toEntrega)
                .toList();
    }

    @Override
    public List<Camion> obtenerCamionesDisponibles() {
        return camionRepository.findAll().stream()
                .filter(Camion::isActivo)
                .filter(camion -> !rutaRepository.existsRutaActivaByCamionId(camion.getId()))
                .toList();
    }

    private Entrega toEntrega(DonacionAsignadaResponse donacion) {
        return new Entrega(
                donacion.id(),
                donacion.idEntidadBeneficiaria() == null ? null : donacion.idEntidadBeneficiaria().toString(),
                donacion.idDonacion() == null ? null : donacion.idDonacion().toString(),
                toDireccion(donacion.direccionEntidad()),
                defaultIfNull(inferirPesoKg(donacion.bienDonado())),
                defaultIfNull(inferirVolumenM3(donacion.bienDonado())),
                EstadoEntrega.PENDIENTE,
                null,
                null,
                false
        );
    }

    private Direccion toDireccion(ar.edu.utn.frba.dtos.commonDto.DireccionResponse direccion) {
        if (direccion == null) {
            return null;
        }
        return new Direccion(
                direccion.calle(),
                direccion.numero(),
                direccion.ciudad(),
                direccion.provincia(),
                0d,
                0d
        );
    }

    private double defaultIfNull(Double value) {
        return value == null ? 0d : value;
    }

    private Double inferirPesoKg(BienDonadoAsignadoResponse bienDonado) {
        if (bienDonado == null || bienDonado.cantidad() == null || bienDonado.unidad() == null) {
            return null;
        }
        return "KG".equalsIgnoreCase(bienDonado.unidad())
                ? bienDonado.cantidad().doubleValue()
                : null;
    }

    private Double inferirVolumenM3(BienDonadoAsignadoResponse bienDonado) {
        if (bienDonado == null || bienDonado.cantidad() == null || bienDonado.unidad() == null) {
            return null;
        }
        if ("LITRO".equalsIgnoreCase(bienDonado.unidad())) {
            return bienDonado.cantidad().doubleValue() / 1000d;
        }
        return null;
    }
}
