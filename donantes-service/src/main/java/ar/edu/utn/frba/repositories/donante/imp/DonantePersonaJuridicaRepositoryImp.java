package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaJuridicaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DonantePersonaJuridicaRepositoryImp implements DonantePersonaJuridicaRepository {
    private final DonantePersonaJuridicaJpaRepository donantePersonaJuridicaJpaRepository;

    public DonantePersonaJuridicaRepositoryImp(DonantePersonaJuridicaJpaRepository donantePersonaJuridicaJpaRepository) {
        this.donantePersonaJuridicaJpaRepository = donantePersonaJuridicaJpaRepository;
    }

    @Override
    public List<DonantePersonaJuridica> findAll() {
        return donantePersonaJuridicaJpaRepository.findAll();
    }

    @Override
    public List<DonantePersonaJuridica> buscarPorRazonSocial(String prefijo) {
        return donantePersonaJuridicaJpaRepository.findTop10ByRazonSocialStartingWithIgnoreCaseOrderByRazonSocialAsc(prefijo);
    }

    @Override
    public Optional<DonantePersonaJuridica> findByDonanteId(UUID id) {
        return donantePersonaJuridicaJpaRepository.findByDonanteId(id);
    }
    @Override public List<DonantePersonaJuridica> findByDonanteIds(java.util.Collection<UUID> ids) { return donantePersonaJuridicaJpaRepository.findByDonanteIdIn(ids); }

    @Override
    public DonantePersonaJuridica save(DonantePersonaJuridica donantePersonaJuridica) {
        return donantePersonaJuridicaJpaRepository.save(donantePersonaJuridica);
    }

    @Override
    public void delete(DonantePersonaJuridica donantePersonaJuridica) {
        donantePersonaJuridicaJpaRepository.delete(donantePersonaJuridica);
    }
}
