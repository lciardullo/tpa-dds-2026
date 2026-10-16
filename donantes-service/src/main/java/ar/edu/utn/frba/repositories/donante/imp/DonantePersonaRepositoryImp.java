package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DonantePersonaRepositoryImp implements DonantePersonaRepository {
    private final DonantePersonaJpaRepository donantePersonaJpaRepository;

    public DonantePersonaRepositoryImp(DonantePersonaJpaRepository donantePersonaJpaRepository) {
        this.donantePersonaJpaRepository = donantePersonaJpaRepository;
    }

    @Override
    public List<DonantePersona> findAll() {
        return donantePersonaJpaRepository.findAll();
    }

    @Override
    public List<DonantePersona> buscarPorDni(String prefijo) {
        return donantePersonaJpaRepository.findTop10ByNumeroDocumentoStartingWithOrderByNumeroDocumentoAsc(prefijo);
    }

    @Override
    public Optional<DonantePersona> findByDonanteId(UUID id) {
        return donantePersonaJpaRepository.findByDonanteId(id);
    }

    @Override
    public java.util.List<DonantePersona> findByNumeroDocumento(String dni) {
        return donantePersonaJpaRepository.findByNumeroDocumento(dni);
    }
    @Override public List<DonantePersona> findByDocumentos(java.util.Collection<String> documentos) { return donantePersonaJpaRepository.findByNumeroDocumentoIn(documentos); }
    @Override public List<DonantePersona> findByDonanteIds(java.util.Collection<UUID> ids) { return donantePersonaJpaRepository.findByDonanteIdIn(ids); }

    @Override
    public DonantePersona save(DonantePersona donantePersona) {
        return donantePersonaJpaRepository.save(donantePersona);
    }

    @Override
    public void delete(DonantePersona donantePersona) {
        donantePersonaJpaRepository.delete(donantePersona);
    }
}
