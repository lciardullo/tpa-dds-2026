package ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface;

import ar.edu.utn.frba.domain.entidad.Necesidad;

import java.util.List;
import java.util.Optional;

public interface NecesidadExtraoridinariaRepository {
    List<Necesidad> findAll();

    Optional<Necesidad> findById(Long id);

    Necesidad save(Necesidad necesidadExtraordinaria);

    void delete(Necesidad necesidadExtraordinaria);
}
