package ar.edu.utn.frba.repositories.donante.imp;

import ar.edu.utn.frba.domain.donante.Donante;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

interface DonanteJpaRepository extends JpaRepository<Donante, UUID> {
    @org.springframework.data.jpa.repository.Query("""
        select new ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository$NombrePersona(
            p.donante.id, concat(p.nombre, ' ', p.apellido))
        from DonantePersona p where p.donante.id in :ids
        """)
    java.util.List<ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository.NombrePersona> nombresPersonas(java.util.List<UUID> ids);
    @org.springframework.data.jpa.repository.Query("select distinct d from Donante d left join fetch d.mediosContacto where d.id in (select p.id from Donante p join p.mediosContacto m where m.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL and lower(m.valor) in :emails)")
    java.util.List<Donante> findByEmails(java.util.Collection<String> emails);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select d from Donante d where d.id = :id")
    java.util.Optional<Donante> bloquearPorId(UUID id);
    @org.springframework.data.jpa.repository.Query("select distinct d from Donante d join d.mediosContacto m where m.tipo = ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL and lower(m.valor) = lower(:email)")
    java.util.List<Donante> findByEmail(String email);
}
