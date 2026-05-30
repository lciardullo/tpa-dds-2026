package ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface;

import ar.edu.utn.frba.domain.entidad.NecesidadExtraordinaria;
import ar.edu.utn.frba.domain.entidad.NecesidadRecurrente;

import java.util.List;
import java.util.Optional;

public interface NecesidadRecurrenteRepository {
    List<NecesidadRecurrente> findAll();

    Optional<NecesidadRecurrente> findById(Long id);

    NecesidadRecurrente save(NecesidadRecurrente necesidadRecurrente);

    void delete(NecesidadRecurrente necesidadRecurrente);
}
