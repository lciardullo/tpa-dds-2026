package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.Donante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

interface DonanteJpaRepository extends JpaRepository<Donante, UUID> {
}
