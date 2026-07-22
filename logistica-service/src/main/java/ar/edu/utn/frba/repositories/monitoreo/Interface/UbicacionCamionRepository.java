package ar.edu.utn.frba.repositories.monitoreo.Interface;

import ar.edu.utn.frba.domain.monitoreo.UbicacionCamion;

import java.util.List;
import java.util.Optional;

public interface UbicacionCamionRepository {

    UbicacionCamion save(UbicacionCamion ubicacionCamion);

    List<UbicacionCamion> findAll();

    List<UbicacionCamion> findByCamionId(Long camionId);

    Optional<UbicacionCamion> findUltimaByCamionId(Long camionId);
}
