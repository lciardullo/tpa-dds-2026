package ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;

import java.util.List;
import java.util.Optional;

public interface EntidadBeneficiariaRepository {
    List<EntidadBeneficiaria> findAll();

    Optional<EntidadBeneficiaria> findById(Long id);

    Optional<EntidadBeneficiaria> bloquearPorId(Long id);

    EntidadBeneficiaria save(EntidadBeneficiaria entidadBeneficiaria);

    void delete(EntidadBeneficiaria entidadBeneficiaria);
}
