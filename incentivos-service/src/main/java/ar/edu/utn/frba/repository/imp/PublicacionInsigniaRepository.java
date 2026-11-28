package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.enumeracion.EstadoPublicacion;
import ar.edu.utn.frba.domain.insignia.PublicacionInsignia;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

public interface PublicacionInsigniaRepository extends JpaRepository<PublicacionInsignia, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select p from PublicacionInsignia p
            where p.redSocial = :redSocial and p.estado = :estado and p.proximoIntento <= :ahora
            order by p.proximoIntento, p.id
            """)
    List<PublicacionInsignia> pendientes(String redSocial, EstadoPublicacion estado, Instant ahora, Pageable pagina);
}
