package ar.edu.utn.frba.service.planificacion;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
                .filter(java.util.Objects::nonNull)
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
        if (entregaGenerada.getIdDonacionSegmentada() == null || entregaGenerada.getIdDonacionSegmentada().isBlank()) {
            return entregaRepository.save(entregaGenerada);
        }

        var existente = entregaRepository.findByIdDonacionSegmentada(entregaGenerada.getIdDonacionSegmentada()).orElse(null);
        if (existente == null) return entregaRepository.save(entregaGenerada);
        return disponibleParaPlanificar(existente) ? actualizarDatos(existente, entregaGenerada) : null;
    }

    private Entrega actualizarDatos(Entrega entregaExistente, Entrega entregaGenerada) {
        boolean debeDesvincularseDeRuta = entregaExistente.getEstado() == EstadoEntrega.REPLANIFICABLE
                || entregaExistente.getEstado() == EstadoEntrega.NO_RECIBIDA
                || entregaExistente.getEstado() == EstadoEntrega.EN_DEPOSITO;

        entregaExistente.setIdEntidadBeneficiaria(entregaGenerada.getIdEntidadBeneficiaria());
        entregaExistente.setIdDonacion(entregaGenerada.getIdDonacion());
        entregaExistente.setIdDonacionSegmentada(entregaGenerada.getIdDonacionSegmentada());
        entregaExistente.setDireccion(entregaGenerada.getDireccion());
        entregaExistente.setPesoKg(entregaGenerada.getPesoKg());
        entregaExistente.setVolumenM3(entregaGenerada.getVolumenM3());
        entregaExistente.setEstado(EstadoEntrega.PENDIENTE);
        entregaExistente.setReplanificable(false);
        entregaExistente.setMotivoFallida(null);
        entregaExistente.setFechaEntrega(null);
        entregaExistente.setRecepcionConfirmada(false);
        entregaExistente.setFotos(new java.util.ArrayList<>());
        entregaExistente.setFotosPublicas(false);
        entregaExistente.setComprobanteUrl(null);

        Entrega entregaActualizada = entregaRepository.save(entregaExistente);
        if (debeDesvincularseDeRuta) {
            desvincularDeRutasActivas(entregaActualizada);
        }
        return entregaActualizada;
    }

    private boolean disponibleParaPlanificar(Entrega existente) {
        if (!existente.getEstadosPendientes().isEmpty()) return false;
        if (existente.getEstado() == EstadoEntrega.EN_REVISION || existente.getEstado() == EstadoEntrega.EN_RUTA
                || existente.getEstado() == EstadoEntrega.ENTREGADA) return false;
        // Una respuesta anterior de Donaciones no debe reabrir una entrega que ya tiene ruta.
        return rutaRepository.findAllRutas().stream()
                .filter(r -> r.getEstado() != EstadoRuta.FINALIZADA && r.getEntregas() != null)
                .flatMap(r -> r.getEntregas().stream())
                .noneMatch(e -> existente.getId().equals(e.getId())
                        && (e.getEstado() == EstadoEntrega.PENDIENTE || e.getEstado() == EstadoEntrega.EN_RUTA));
    }

    private void desvincularDeRutasActivas(Entrega entrega) {
        List<RutaPlanificada> rutas = Optional.ofNullable(rutaRepository.findAllRutas()).orElse(List.of());
        rutas.stream()
                .filter(ruta -> ruta.getEstado() != EstadoRuta.FINALIZADA)
                .filter(ruta -> ruta.getEntregas() != null)
                .filter(ruta -> ruta.getEntregas().stream().anyMatch(entregaEnRuta -> entregaEnRuta.getId().equals(entrega.getId())))
                .forEach(ruta -> {
                    ruta.quitarEntrega(entrega.getId());
                    if (ruta.noTieneEntregas()) {
                        rutaRepository.deleteRuta(ruta);
                        return;
                    }
                    rutaRepository.saveRuta(ruta);
                });
    }
}
