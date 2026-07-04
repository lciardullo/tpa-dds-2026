package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanificacionDataProviderImpl implements PlanificacionDataProvider {

    private final CamionRepository camionRepository;
    private final RutaRepository rutaRepository;
    private final DonacionesAdapter donacionesAdapter;
    private final DonacionesAdapterMapper donacionesAdapterMapper;
    private final EntregaRepository entregaRepository;

    public PlanificacionDataProviderImpl(CamionRepository camionRepository,
                                         RutaRepository rutaRepository,
                                         DonacionesAdapter donacionesAdapter,
                                         DonacionesAdapterMapper donacionesAdapterMapper,
                                         EntregaRepository entregaRepository) {
        this.camionRepository = camionRepository;
        this.rutaRepository = rutaRepository;
        this.donacionesAdapter = donacionesAdapter;
        this.donacionesAdapterMapper = donacionesAdapterMapper;
        this.entregaRepository = entregaRepository;
    }

    @Override
    public List<Entrega> obtenerDonacionesAsignadasParaPlanificar() {
        return donacionesAdapter.obtenerDonacionesAsignadas().stream()
                .map(donacionesAdapterMapper::toEntrega)
                .map(this::reutilizarOPersistir)
                .toList();
    }

    @Override
    public List<Camion> obtenerCamionesDisponibles() {
        return camionRepository.findAll().stream()
                .filter(Camion::isActivo)
                .filter(camion -> !rutaRepository.existsRutaActivaByCamionId(camion.getId()))
                .toList();
    }

    private Entrega reutilizarOPersistir(Entrega entregaGenerada) {
        if (entregaGenerada.getIdDonacion() == null || entregaGenerada.getIdDonacion().isBlank()) {
            return entregaRepository.save(entregaGenerada);
        }

        return entregaRepository.findByIdDonacion(entregaGenerada.getIdDonacion())
                .map(entregaExistente -> actualizarDatos(entregaExistente, entregaGenerada))
                .orElseGet(() -> entregaRepository.save(entregaGenerada));
    }

    private Entrega actualizarDatos(Entrega entregaExistente, Entrega entregaGenerada) {
        entregaExistente.setIdEntidadBeneficiaria(entregaGenerada.getIdEntidadBeneficiaria());
        entregaExistente.setDireccion(entregaGenerada.getDireccion());
        entregaExistente.setPesoKg(entregaGenerada.getPesoKg());
        entregaExistente.setVolumenM3(entregaGenerada.getVolumenM3());
        return entregaRepository.save(entregaExistente);
    }
}
