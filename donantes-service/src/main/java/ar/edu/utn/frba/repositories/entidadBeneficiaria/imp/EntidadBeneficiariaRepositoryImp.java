package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class EntidadBeneficiariaRepositoryImp implements EntidadBeneficiariaRepository {
    private final EntidadBeneficiariaJpaRepository entidadBeneficiariaJpaRepository;

    public EntidadBeneficiariaRepositoryImp(EntidadBeneficiariaJpaRepository entidadBeneficiariaJpaRepository) {
        this.entidadBeneficiariaJpaRepository = entidadBeneficiariaJpaRepository;
    }

    @Override
    public List<EntidadBeneficiaria> findAll() {
        return entidadBeneficiariaJpaRepository.findAll();
    }

    @Override
    public Optional<EntidadBeneficiaria> findById(Long id) {
        return entidadBeneficiariaJpaRepository.findById(id);
    }

    @Override
    public Optional<EntidadBeneficiaria> bloquearPorId(Long id) {
        return entidadBeneficiariaJpaRepository.bloquearPorId(id);
    }

    @Override
    public EntidadBeneficiaria save(EntidadBeneficiaria entidadBeneficiaria) {
        return entidadBeneficiariaJpaRepository.save(entidadBeneficiaria);
    }

    @Override
    public void delete(EntidadBeneficiaria entidadBeneficiaria) {
        entidadBeneficiariaJpaRepository.delete(entidadBeneficiaria);
    }
}
