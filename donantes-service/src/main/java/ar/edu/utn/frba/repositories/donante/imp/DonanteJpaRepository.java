package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.Donante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

interface DonanteJpaRepository extends JpaRepository<Donante, UUID> {
    @org.springframework.data.jpa.repository.Query("select distinct d from Donante d join d.mediosContacto m where m.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL and lower(m.valor) = lower(:email)")
    java.util.List<Donante> findByEmail(String email);
}
