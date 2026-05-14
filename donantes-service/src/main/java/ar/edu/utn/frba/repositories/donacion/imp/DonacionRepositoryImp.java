package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonacionRepositoryImp implements DonacionRepository {

    private final List<Donacion> donaciones = new ArrayList<>();
    private final List<DonacionSegmentada> donacionesSegmentadas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorIdDonacion = new GeneradorIdSecuencial();
    private final GeneradorIdSecuencial generadorIdDonacionSegmentada = new GeneradorIdSecuencial();

    @Override
    public List<Donacion> findAll() {
        return new ArrayList<>(donaciones);
    }

    @Override
    public Optional<Donacion> findById(Long id) {
        return donaciones.stream().filter(donacion -> donacion.getId().equals(id)).findFirst();
    }

    @Override
    public Donacion save(Donacion donacion) {
        if (donacion.getId() == null) {
            donacion.setId(generadorIdDonacion.siguiente());
            donaciones.add(donacion);
            return donacion;
        }
        delete(donacion);
        donaciones.add(donacion);
        return donacion;
    }

    @Override
    public List<DonacionSegmentada> findSegmentadasByDonacionId(Long donacionId) {
        return donacionesSegmentadas.stream()
                .filter(donacionSegmentada -> donacionSegmentada.getIdDonacion().equals(donacionId))
                .toList();
    }

    @Override
    public List<DonacionSegmentada> saveSegmentadas(Long donacionId, List<DonacionSegmentada> segmentadas) {
        deleteSegmentadasByDonacionId(donacionId);

        List<DonacionSegmentada> nuevasSegmentadas = new ArrayList<>();
        for (DonacionSegmentada segmentada : segmentadas) {
            segmentada.setIdDonacion(donacionId);
            if (segmentada.getId() == null) {
                segmentada.setId(generadorIdDonacionSegmentada.siguiente());
            }
            donacionesSegmentadas.add(segmentada);
            nuevasSegmentadas.add(segmentada);
        }
        return nuevasSegmentadas;
    }

    @Override
    public void deleteSegmentadasByDonacionId(Long donacionId) {
        donacionesSegmentadas.removeIf(segmentada -> segmentada.getIdDonacion().equals(donacionId));
    }

    @Override
    public void delete(Donacion donacion) {
        if (donacion.getId() == null) {
            return;
        }
        donaciones.removeIf(d -> d.getId().equals(donacion.getId()));
    }
}
