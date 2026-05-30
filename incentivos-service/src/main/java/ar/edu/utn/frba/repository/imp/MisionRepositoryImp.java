package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.insignia.Insignia;
import ar.edu.utn.frba.domain.mision.Mision;
import ar.edu.utn.frba.repository.MisionRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class MisionRepositoryImp implements MisionRepository {

    private final List<Mision> misiones = new ArrayList<>();
    private final GeneradorIdSecuencial generadorIdMision = new GeneradorIdSecuencial();
    private final GeneradorIdSecuencial generadorIdInsignia = new GeneradorIdSecuencial();

    @Override
    public Mision save(Mision mision) {
        if (mision.getId() == null) {
            mision.setId(generadorIdMision.siguiente());
        }

        Insignia insignia = mision.getInsignia();
        if (insignia != null && insignia.getId() == null) {
            insignia.setId(generadorIdInsignia.siguiente());
        }

        misiones.removeIf(existing -> existing.getId().equals(mision.getId()));
        misiones.add(mision);
        return mision;
    }

    @Override
    public List<Mision> findAll() {
        return new ArrayList<>(misiones);
    }
}
