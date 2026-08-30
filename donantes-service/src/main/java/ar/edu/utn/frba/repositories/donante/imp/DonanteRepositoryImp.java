package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DonanteRepositoryImp implements DonanteRepository {
    private final DonanteJpaRepository donanteJpaRepository;

    public DonanteRepositoryImp(DonanteJpaRepository donanteJpaRepository) {
        this.donanteJpaRepository = donanteJpaRepository;
    }

    @Override
    public List<Donante> findAll() {
        return donanteJpaRepository.findAll();
    }

    @Override
    public Optional<Donante> findById(Long id) {
        return donanteJpaRepository.findById(id);
    }

    @Override
    public Donante save(Donante donante) {
        return donanteJpaRepository.save(donante);
    }

    @Override
    public void delete(Donante donante) {
        donanteJpaRepository.delete(donante);
    }
}
