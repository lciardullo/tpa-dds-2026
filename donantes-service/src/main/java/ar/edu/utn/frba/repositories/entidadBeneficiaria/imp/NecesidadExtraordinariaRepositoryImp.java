package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.NecesidadExtraordinaria;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadExtraoridinariaRepository;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class NecesidadExtraordinariaRepositoryImp implements NecesidadExtraoridinariaRepository {
    private final List<NecesidadExtraordinaria> necesidadExtraordinarias = new ArrayList<>();
    private final GeneradorIdSecuencial generadorId = new GeneradorIdSecuencial();

    @Override
    public List<NecesidadExtraordinaria> findAll() {
        return new ArrayList<>(necesidadExtraordinarias);
    }

    @Override
    public Optional<NecesidadExtraordinaria> findById(Long id) {
        return necesidadExtraordinarias.stream().filter(entidad -> entidad.getId().equals(id)).findFirst();
    }

    @Override
    public NecesidadExtraordinaria save(NecesidadExtraordinaria necesidadExtraordinaria) {
        if (necesidadExtraordinaria.getId() == null) {
            necesidadExtraordinaria.setId(generadorId.siguiente());
            necesidadExtraordinarias.add(necesidadExtraordinaria);
            return necesidadExtraordinaria;
        }
        delete(necesidadExtraordinaria);
        necesidadExtraordinarias.add(necesidadExtraordinaria);
        return necesidadExtraordinaria;
    }

    @Override
    public void delete(NecesidadExtraordinaria necesidadExtraordinaria) {
        if (necesidadExtraordinaria.getId() == null) {
            return;
        }
        necesidadExtraordinarias.removeIf(entidad -> entidad.getId().equals(necesidadExtraordinaria.getId()));
    }
}
