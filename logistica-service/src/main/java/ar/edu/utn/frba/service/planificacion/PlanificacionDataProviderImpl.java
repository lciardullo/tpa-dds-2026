package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanificacionDataProviderImpl implements PlanificacionDataProvider {

    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;
    private final DonacionesAdapter donacionesAdapter;
    private final DonacionesAdapterMapper donacionesAdapterMapper;

    public PlanificacionDataProviderImpl(CamionRepository camionRepository,
                                         RutaRepository rutaRepository,
                                         DonacionesAdapter donacionesAdapter,
                                         DonacionesAdapterMapper donacionesAdapterMapper) {
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
        this.donacionesAdapter = donacionesAdapter;
        this.donacionesAdapterMapper = donacionesAdapterMapper;
    }

    @Override
    public List<Entrega> obtenerDonacionesAsignadasParaPlanificar() {
        return donacionesAdapter.obtenerDonacionesAsignadas().stream()
                .map(donacionesAdapterMapper::toEntrega)
                .toList();
    }

    @Override
    public List<Camion> obtenerCamionesDisponibles() {
        return camionRepository.findAll().stream()
                .filter(Camion::isActivo)
                .filter(camion -> !rutaRepository.existsRutaActivaByCamionId(camion.getId()))
                .toList();
    }
}
