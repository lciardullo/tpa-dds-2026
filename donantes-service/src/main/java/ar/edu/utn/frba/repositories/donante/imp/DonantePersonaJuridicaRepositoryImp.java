package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.DonantePersonaJuridica;
import ar.edu.utn.frba.repositories.donante.Interface.DonantePersonaJuridicaRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class DonantePersonaJuridicaRepositoryImp implements DonantePersonaJuridicaRepository {
    private final List<DonantePersonaJuridica> donantesPersonasJuridicas = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public List<DonantePersonaJuridica> findAll() {
        return new ArrayList<>(donantesPersonasJuridicas);
    }

    @Override
    public Optional<DonantePersonaJuridica> findById(Long id) {
        return donantesPersonasJuridicas.stream()
                .filter(p -> p.getDonante().getId().equals(id))
                .findFirst();
    }

    @Override
    public DonantePersonaJuridica save(DonantePersonaJuridica donantePersonaJuridica) {
        if (donantePersonaJuridica.getDonante().getId() == null) {
            donantePersonaJuridica.getDonante().setId(generadorId.siguiente());
            donantesPersonasJuridicas.add(donantePersonaJuridica);
            return donantePersonaJuridica;
        }
        delete(donantePersonaJuridica);
        donantesPersonasJuridicas.add(donantePersonaJuridica);
        return donantePersonaJuridica;
    }

    @Override
    public void delete(DonantePersonaJuridica donantePersonaJuridica) {
        if (donantePersonaJuridica.getDonante().getId() == null) {
            return;
        }
        donantesPersonasJuridicas.removeIf(p -> p.getDonante().getId().equals(donantePersonaJuridica.getDonante().getId()));
    }
}

