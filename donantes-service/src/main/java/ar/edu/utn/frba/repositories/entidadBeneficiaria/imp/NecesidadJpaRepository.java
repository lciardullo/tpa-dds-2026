package ar.edu.utn.frba.repositories.entidadBeneficiaria.imp;

import ar.edu.utn.frba.domain.entidad.Necesidad;
import org.springframework.data.jpa.repository.JpaRepository;

interface NecesidadJpaRepository extends JpaRepository<Necesidad, Long> {
}
