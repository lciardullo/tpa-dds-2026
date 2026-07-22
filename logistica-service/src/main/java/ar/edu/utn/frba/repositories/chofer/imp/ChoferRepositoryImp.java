package ar.edu.utn.frba.repositories.chofer.imp;

import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class ChoferRepositoryImp implements ChoferRepository {

    private final List<Chofer> choferes = new ArrayList<>();
    private final GeneradorIdSecuencial generadorIdChofer = new GeneradorIdSecuencial();

    @Override
    public List<Chofer> findAll() {
        return new ArrayList<>(choferes);
    }

    @Override
    public Optional<Chofer> findById(Long id) {
        return choferes.stream().filter(chofer -> chofer.getId().equals(id)).findFirst();
    }

    @Override
    public Chofer save(Chofer chofer) {
        if (chofer.getId() == null) {
            chofer.setId(generadorIdChofer.siguiente());
            choferes.add(chofer);
            return chofer;
        }
        delete(chofer);
        choferes.add(chofer);
        return chofer;
    }

    @Override
    public void delete(Chofer chofer) {
        if (chofer.getId() == null) {
            return;
        }
        choferes.removeIf(actual -> actual.getId().equals(chofer.getId()));
    }
}
