package ar.edu.utn.frba.event.notificaciones;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;

public interface NotificacionOutboxRepository extends JpaRepository<NotificacionOutboxEntry, String> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from NotificacionOutboxEntry e where e.enviado = false and e.proximoIntento <= :ahora order by e.proximoIntento, e.id")
    List<NotificacionOutboxEntry> pendientes(Instant ahora, Pageable pagina);
}
