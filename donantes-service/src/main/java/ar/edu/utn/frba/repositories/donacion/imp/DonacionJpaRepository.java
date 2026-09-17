package ar.edu.utn.frba.repositories.donacion.imp;

import ar.edu.utn.frba.domain.donacion.Donacion;
import org.springframework.data.jpa.repository.JpaRepository;

interface DonacionJpaRepository extends JpaRepository<Donacion, Long> {
}
