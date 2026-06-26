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
    public List<DeliveryDto> obtenerDonacionesAsignadasParaPlanificar() {
        List<DonacionAsignadaResponse> donaciones = donacionesClient.obtenerDonacionesAsignadas();

        return donaciones.stream()
                .map(donacion -> new DeliveryDto(
                        donacion.id().toString(),
                        null,                           // latitud
                        null,                           // longitud
                        donacion.direccionEntidad(),
                        null,                           // peso
                        null                            // volumen
                ))
                .toList();
    }

    @Override
    public List<TruckDto> obtenerCamionesDisponibles() {
        return camionRepository.findAll().stream()
                .filter(Camion::isActivo)
                .filter(camion -> !rutaRepository.existsRutaActivaByCamionId(camion.getId()))
                .map(camion -> new TruckDto(
                        camion.getId().toString(),
                        camion.getCapacidadCargaKg(),
                        camion.getCapacidadVolumenM3()
                ))
                .toList();
    }
}