package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;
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
    public Optional<DonacionSegmentada> findSegmentadasByDonacionId(Long id) {
        return donacionesSegmentadas.stream()
                .filter(donacionSegmentada -> donacionSegmentada.getId().equals(id))
                .findFirst();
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
    public void saveSegmentadaIndividual(DonacionSegmentada donacionSegmentada){
        deleteSegmentadas(donacionSegmentada);
        donacionesSegmentadas.add(donacionSegmentada);
    }

    @Override
    public void deleteSegmentadasByDonacionId(Long donacionId) {
        donacionesSegmentadas.removeIf(segmentada -> segmentada.getIdDonacion().equals(donacionId));
    }

    public void deleteSegmentadas(DonacionSegmentada donacionSegmentada) {
        donacionesSegmentadas.removeIf(segmentada -> segmentada.equals(donacionSegmentada));
    }

    @Override
    public void delete(Donacion donacion) {
        if (donacion.getId() == null) {
            return;
        }
        donaciones.removeIf(d -> d.getId().equals(donacion.getId()));
    }

    @Override
    public List<DonacionSegmentada>  obtenerDonacionesSegmentadas(){
        return new ArrayList<>(this.donacionesSegmentadas);
    }


    @Override
    public List<DonacionSegmentada>  buscarPorEstado(EstadoDonacion estado){
        List<DonacionSegmentada> donaciones = this.obtenerDonacionesSegmentadas();
        List<DonacionSegmentada> donacionesEnEstado = new ArrayList<>();

        for (DonacionSegmentada donacion : donaciones) {

            if (donacion.getEstadoActual().getClass().equals(estado.getClass())) {
                donacionesEnEstado.add(donacion);
            }
        }
        return donacionesEnEstado;
    }
}
