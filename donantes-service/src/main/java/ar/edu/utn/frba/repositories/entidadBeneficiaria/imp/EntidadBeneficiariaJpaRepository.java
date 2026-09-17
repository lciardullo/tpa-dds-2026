package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import org.springframework.data.jpa.repository.JpaRepository;

interface EntidadBeneficiariaJpaRepository extends JpaRepository<EntidadBeneficiaria, Long> {
}
