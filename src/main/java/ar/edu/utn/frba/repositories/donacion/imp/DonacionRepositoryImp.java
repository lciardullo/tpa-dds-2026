package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonacionRepositoryImp implements DonacionRepository {

    private final List<Donacion> donacions = new ArrayList<>();

    @Override
    public List<Donacion> findAll() {
        return new ArrayList<>(donacions);
    }

    @Override
    public Optional<Donacion> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public Donacion save(Donacion donacion) {
        return null;
    }

    @Override
    public void delete(Donacion donacion) {
    }
}
