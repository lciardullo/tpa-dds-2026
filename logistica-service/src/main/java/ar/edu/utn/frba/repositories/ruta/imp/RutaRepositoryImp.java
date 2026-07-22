package ar.edu.utn.frba.repositories.ruta.imp;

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

    private final List<RutaPlanificada> rutaPlanificadas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorIdRuta = new GeneradorIdSecuencial();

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
        return rutaPlanificadas.stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getCamion() != null && rutaPlanificada.getCamion().getId().equals(camionId));
    }

    @Override
    public boolean existsRutaByChoferId(Long choferId) {
        return rutaPlanificadas.stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getChofer() != null && rutaPlanificada.getChofer().getId().equals(choferId));
    }

    @Override
    public boolean existsRutaActivaByCamionId(Long camionId) {
        return rutaPlanificadas.stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getCamion() != null &&
                        rutaPlanificada.getCamion().getId().equals(camionId) &&
                        rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)
        );
    }

    @Override
    public boolean existsRutaActivaByChoferId(Long choferId) {
        return rutaPlanificadas.stream().anyMatch(rutaPlanificada ->
                rutaPlanificada.getChofer() != null &&
                        rutaPlanificada.getChofer().getId().equals(choferId) &&
                        rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)
        );
    }
}
