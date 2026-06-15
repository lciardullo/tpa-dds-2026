package ar.edu.utn.frba.repositories.ruta.imp;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class RutaRepositoryImp implements RutaRepository {

    private final List<Camion> camiones = new ArrayList<>();
    private final List<Chofer> choferes = new ArrayList<>();
    private final List<RutaPlanificada> rutaPlanificadas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorIdCamion = new GeneradorIdSecuencial();
    private final GeneradorIdSecuencial generadorIdChofer = new GeneradorIdSecuencial();
    private final GeneradorIdSecuencial generadorIdRuta = new GeneradorIdSecuencial();

    @Override
    public List<Camion> findAllCamiones() {
        return new ArrayList<>(camiones);
    }

    @Override
    public Optional<Camion> findCamionById(Long id) {
        return camiones.stream().filter(camion -> camion.getId().equals(id)).findFirst();
    }

    @Override
    public Camion saveCamion(Camion camion) {
        if (camion.getId() == null) {
            camion.setId(generadorIdCamion.siguiente());
            camiones.add(camion);
            return camion;
        }
        deleteCamion(camion);
        camiones.add(camion);
        return camion;
    }

    @Override
    public void deleteCamion(Camion camion) {
        if (camion.getId() == null) {
            return;
        }
        camiones.removeIf(actual -> actual.getId().equals(camion.getId()));
    }

    @Override
    public List<Chofer> findAllChoferes() {
        return new ArrayList<>(choferes);
    }

    @Override
    public Optional<Chofer> findChoferById(Long id) {
        return choferes.stream().filter(chofer -> chofer.getId().equals(id)).findFirst();
    }

    @Override
    public Chofer saveChofer(Chofer chofer) {
        if (chofer.getId() == null) {
            chofer.setId(generadorIdChofer.siguiente());
            choferes.add(chofer);
            return chofer;
        }
        deleteChofer(chofer);
        choferes.add(chofer);
        return chofer;
    }

    @Override
    public void deleteChofer(Chofer chofer) {
        if (chofer.getId() == null) {
            return;
        }
        choferes.removeIf(actual -> actual.getId().equals(chofer.getId()));
    }

    @Override
    public List<RutaPlanificada> findAllRutas() {
        return new ArrayList<>(rutaPlanificadas);
    }

    @Override
    public Optional<RutaPlanificada> findRutaById(Long id) {
        return rutaPlanificadas.stream().filter(rutaPlanificada -> rutaPlanificada.getId().equals(id)).findFirst();
    }

    @Override
    public RutaPlanificada saveRuta(RutaPlanificada rutaPlanificada) {
        if (rutaPlanificada.getId() == null) {
            rutaPlanificada.setId(generadorIdRuta.siguiente());
            rutaPlanificadas.add(rutaPlanificada);
            return rutaPlanificada;
        }
        deleteRuta(rutaPlanificada);
        rutaPlanificadas.add(rutaPlanificada);
        return rutaPlanificada;
    }

    @Override
    public void deleteRuta(RutaPlanificada rutaPlanificada) {
        if (rutaPlanificada.getId() == null) {
            return;
        }
        rutaPlanificadas.removeIf(actual -> actual.getId().equals(rutaPlanificada.getId()));
    }

    @Override
    public boolean existsRutaByCamionId(Long camionId) {
        return rutaPlanificadas.stream().anyMatch(rutaPlanificada -> rutaPlanificada.getCamionId().equals(camionId));
    }

    @Override
    public boolean existsRutaByChoferId(Long choferId) {
        return rutaPlanificadas.stream().anyMatch(rutaPlanificada -> rutaPlanificada.getChoferId().equals(choferId));
    }

    @Override
    public boolean existsRutaActivaByCamionId(Long camionId) {
        return rutaPlanificadas.stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getCamionId().equals(camionId) && rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)
        );
    }

    @Override
    public boolean existsRutaActivaByChoferId(Long choferId) {
        return rutaPlanificadas.stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getChoferId().equals(choferId) && rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)
        );
    }
}
