package ar.edu.utn.frba.repositories.donacion.Interface;

import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;

import java.util.List;
import java.util.Optional;

public interface DonacionRepository {

    List<Donacion> findAll();

    Optional<Donacion> findById(Long id);

    Donacion save(Donacion donacion);

    List<DonacionSegmentada> findSegmentadasByDonacionId(Long donacionId);

    List<DonacionSegmentada> saveSegmentadas(Long donacionId, List<DonacionSegmentada> donacionesSegmentadas);

    void deleteSegmentadasByDonacionId(Long donacionId);

    void delete(Donacion donacion);
}
