package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.bien.BienDonado;
import org.springframework.data.jpa.repository.JpaRepository;

interface BienDonadoJpaRepository extends JpaRepository<BienDonado, Long> {
}
