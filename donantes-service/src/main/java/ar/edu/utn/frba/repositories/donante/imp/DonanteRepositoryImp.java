package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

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
    public Optional<Donante> findById(UUID id) {
        return donanteJpaRepository.findById(id);
    }

    @Override
    public Donante save(Donante donante) {
        return donanteJpaRepository.save(donante);
    }

    @Override
    public Optional<Donante> bloquearPorId(UUID id) {
        return donanteJpaRepository.bloquearPorId(id);
    }

    @Override
    public List<Donante> findByEmail(String email) {
        return donanteJpaRepository.findByEmail(email);
    }
    @Override public List<Donante> findByEmails(java.util.Collection<String> emails) { return donanteJpaRepository.findByEmails(emails); }

    @Override
    public List<NombrePersona> nombresPersonas(List<UUID> ids) {
        return ids.isEmpty() ? List.of() : donanteJpaRepository.nombresPersonas(ids);
    }

    @Override
    public void delete(Donante donante) {
        donanteJpaRepository.delete(donante);
    }
}
