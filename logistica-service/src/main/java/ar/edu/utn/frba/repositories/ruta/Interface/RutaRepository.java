package ar.edu.utn.frba.repositories.ruta.Interface;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;

import java.util.List;
import java.util.Optional;

public interface RutaRepository {

    List<Camion> findAllCamiones();

    Optional<Camion> findCamionById(Long id);

    Camion saveCamion(Camion camion);

    void deleteCamion(Camion camion);

    List<Chofer> findAllChoferes();

    Optional<Chofer> findChoferById(Long id);

    Chofer saveChofer(Chofer chofer);

    void deleteChofer(Chofer chofer);

    List<RutaPlanificada> findAllRutas();

    Optional<RutaPlanificada> findRutaById(Long id);

    RutaPlanificada saveRuta(RutaPlanificada rutaPlanificada);

    void deleteRuta(RutaPlanificada rutaPlanificada);

    boolean existsRutaByCamionId(Long camionId);

    boolean existsRutaByChoferId(Long choferId);

    boolean existsRutaActivaByCamionId(Long camionId);

    boolean existsRutaActivaByChoferId(Long choferId);
}
