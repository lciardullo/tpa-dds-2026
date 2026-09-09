package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.Rubro;
import ar.edu.utn.frba.repositories.donante.Interface.RubroRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RubroRepositoryImp implements RubroRepository {
    private final RubroJpaRepository rubroJpaRepository;

    public RubroRepositoryImp(RubroJpaRepository rubroJpaRepository) {
        this.rubroJpaRepository = rubroJpaRepository;
    }

    public List<Rubro> findAll() {
        return rubroJpaRepository.findAll();
    }

    public Optional<Rubro> findById(Long id) {
        return rubroJpaRepository.findById(id);
    }

    public Rubro save(Rubro rubro) {
        return rubroJpaRepository.save(rubro);
    }
}
