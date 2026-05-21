package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadRecurrenteRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class NecesidadRecurrenteRepositoryImp implements NecesidadRecurrenteRepository {
    private final List<NecesidadRecurrente> necesidadRecurrentes = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public List<NecesidadRecurrente> findAll() {
        return new ArrayList<>(necesidadRecurrentes);
    }

    @Override
    public Optional<NecesidadRecurrente> findById(Long id) {
        return necesidadRecurrentes.stream().filter(entidad -> entidad.getId().equals(id)).findFirst();
    }

    @Override
    public NecesidadRecurrente save(NecesidadRecurrente necesidadRecurrente) {
        if (necesidadRecurrente.getId() == null) {
            necesidadRecurrente.setId(generadorId.siguiente());
            necesidadRecurrentes.add(necesidadRecurrente);
            return necesidadRecurrente;
        }
        delete(necesidadRecurrente);
        necesidadRecurrentes.add(necesidadRecurrente);
        return necesidadRecurrente;
    }

    @Override
    public void delete(NecesidadRecurrente necesidadRecurrente) {
        if (necesidadRecurrente.getId() == null) {
            return;
        }
        necesidadRecurrentes.removeIf(entidad -> entidad.getId().equals(necesidadRecurrente.getId()));
    }
}
