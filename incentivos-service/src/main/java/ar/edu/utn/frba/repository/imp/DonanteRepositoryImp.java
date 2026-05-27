package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonanteRepositoryImp implements DonanteRepository {

    private final List<Donante> donantes = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public Optional<Donante> findById(Long id) {
        return donantes.stream()
            .filter(d -> d.getDonanteId() != null && d.getDonanteId().equals(id))
            .findFirst();
    }

    @Override
    public List<Donante> findAll() {
        return new ArrayList<>(donantes);
    }

    @Override
    public Donante save(Donante donante) {
        if (donante.getId() == null) {
            donante.setId(generadorId.siguiente());
            donantes.add(donante);
            return donante;
        }
        delete(donante);
        donantes.add(donante);
        return donante;
    }

    @Override
    public void delete(Donante donante) {
        if (donante.getId() == null) {
            return;
        }
        donantes.removeIf(d -> d.getId().equals(donante.getId()));
    }
}
