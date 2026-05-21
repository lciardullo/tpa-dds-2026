package ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface;

import ar.edu.utn.frba.domain.entidad.NecesidadExtraordinaria;
import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;

import java.util.List;
import java.util.Optional;

public interface NecesidadExtraoridinariaRepository {
    List<NecesidadExtraordinaria> findAll();

    Optional<NecesidadExtraordinaria> findById(Long id);

    NecesidadExtraordinaria save(NecesidadExtraordinaria necesidadExtraordinaria);

    void delete(NecesidadExtraordinaria necesidadExtraordinaria);
}
