package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.Rubro;
import org.springframework.data.jpa.repository.JpaRepository;

interface RubroJpaRepository extends JpaRepository<Rubro, Long> {
}
