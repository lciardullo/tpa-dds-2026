package ar.edu.utn.frba.repositories.camion.imp;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CamionRepositoryImp implements CamionRepository {

    private final List<Camion> camiones = new ArrayList<>();
    private final GeneradorIdSecuencial generadorIdCamion = new GeneradorIdSecuencial();

    @Override
    public List<Camion> findAll() {
        return new ArrayList<>(camiones);
    }

    @Override
    public Optional<Camion> findById(Long id) {
        return camiones.stream().filter(camion -> camion.getId().equals(id)).findFirst();
    }

    @Override
    public Camion save(Camion camion) {
        if (camion.getId() == null) {
            camion.setId(generadorIdCamion.siguiente());
            camiones.add(camion);
            return camion;
        }
        delete(camion);
        camiones.add(camion);
        return camion;
    }

    @Override
    public void delete(Camion camion) {
        if (camion.getId() == null) {
            return;
        }
        camiones.removeIf(actual -> actual.getId().equals(camion.getId()));
    }
}
