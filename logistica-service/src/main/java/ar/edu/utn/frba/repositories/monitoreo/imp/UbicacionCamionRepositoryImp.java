package ar.edu.utn.frba.repositories.monitoreo.imp;

import ar.edu.utn.frba.domain.monitoreo.UbicacionCamion;
import ar.edu.utn.frba.repositories.monitoreo.Interface.UbicacionCamionRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Repository
public class UbicacionCamionRepositoryImp implements UbicacionCamionRepository {

    private final List<UbicacionCamion> ubicaciones = new CopyOnWriteArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public UbicacionCamion save(UbicacionCamion ubicacionCamion) {
        if (ubicacionCamion.getId() == null) {
            ubicacionCamion.setId(generadorId.siguiente());
        }

        ubicaciones.add(ubicacionCamion);
        return ubicacionCamion;
    }

    @Override
    public List<UbicacionCamion> findAll() {
        return List.copyOf(ubicaciones);
    }

    @Override
    public List<UbicacionCamion> findByCamionId(Long camionId) {
        return ubicaciones.stream()
                .filter(ubicacion -> ubicacion.getCamionId().equals(camionId))
                .toList();
    }

    @Override
    public Optional<UbicacionCamion> findUltimaByCamionId(Long camionId) {
        return ubicaciones.stream()
                .filter(ubicacion -> ubicacion.getCamionId().equals(camionId))
                .max(Comparator.comparing(UbicacionCamion::getFechaHoraRecepcion));
    }
}
