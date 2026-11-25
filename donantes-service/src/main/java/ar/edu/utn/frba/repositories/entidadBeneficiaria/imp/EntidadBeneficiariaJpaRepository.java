package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

interface EntidadBeneficiariaJpaRepository extends JpaRepository<EntidadBeneficiaria, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EntidadBeneficiaria e where e.id = :id")
    Optional<EntidadBeneficiaria> bloquearPorId(@Param("id") Long id);
}
