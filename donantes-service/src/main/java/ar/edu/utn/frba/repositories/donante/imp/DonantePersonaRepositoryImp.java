package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonantePersonaRepositoryImp implements DonantePersonaRepository {
    private final List<DonantePersona> donantesPersonas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public List<DonantePersona> findAll() {
        return new ArrayList<>(donantesPersonas);
    }

    @Override
    public Optional<DonantePersona> findById(Long id) {
        return donantesPersonas.stream().filter(p -> p.getDonante().getId().equals(id)).findFirst();
    }

    @Override
    public DonantePersona save(DonantePersona donantePersona) {
        if (donantePersona.getDonante().getId() == null) {
            donantePersona.getDonante().setId(generadorId.siguiente());
            donantesPersonas.add(donantePersona);
            return donantePersona;
        }
        delete(donantePersona);
        donantesPersonas.add(donantePersona);
        return donantePersona;
    }

    @Override
    public void delete(DonantePersona donantePersona) {
        if (donantePersona.getDonante().getId() == null) {
            return;
        }
        donantesPersonas.removeIf(p -> p.getDonante().getId().equals(donantePersona.getDonante().getId()));
    }
}
