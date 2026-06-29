package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.client.donaciones.DonacionesClient.BienDonadoAsignadoResponse;
import ar.edu.utn.frba.client.donaciones.DonacionesClient;
import ar.edu.utn.frba.client.donaciones.DonacionesClient.DonacionAsignadaResponse;
import ar.edu.utn.frba.domain.adapter.model.DeliveryPlanificacion;
import ar.edu.utn.frba.domain.adapter.model.TruckPlanificacion;
import ar.edu.utn.frba.domain.camion.Camion;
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
    public List<DeliveryPlanificacion> obtenerDonacionesAsignadasParaPlanificar() {
        List<DonacionAsignadaResponse> donaciones = donacionesClient.obtenerDonacionesAsignadas();

        return donaciones.stream()
                .map(donacion -> new DeliveryPlanificacion(
                        donacion.id().toString(),
                        null,
                        null,
                        formatDireccion(donacion.direccionEntidad()),
                        inferirPesoKg(donacion.bienDonado()),
                        inferirVolumenM3(donacion.bienDonado())
                ))
                .toList();
    }

    @Override
    public List<TruckPlanificacion> obtenerCamionesDisponibles() {
        return camionRepository.findAll().stream()
                .filter(Camion::isActivo)
                .filter(camion -> !rutaRepository.existsRutaActivaByCamionId(camion.getId()))
                .map(camion -> new TruckPlanificacion(
                        camion.getId().toString(),
                        (double) camion.getCapacidadCargaKg(),
                        (double) camion.getCapacidadVolumenM3()
                ))
                .toList();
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

    private String formatDireccion(ar.edu.utn.frba.dtos.commonDto.DireccionResponse direccion) {
        if (direccion == null) {
            return null;
        }
        return String.join(", ",
                direccion.calle() + " " + direccion.numero(),
                direccion.ciudad(),
                direccion.provincia());
    }
}
