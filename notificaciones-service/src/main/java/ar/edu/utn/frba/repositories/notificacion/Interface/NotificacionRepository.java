package ar.edu.utn.frba.repositories.notificacion.Interface;

import ar.edu.utn.frba.domain.notificacion.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, String> {
  List<Notificacion> findByDestinatarioId(String destinatarioId);
  java.util.Optional<Notificacion> findByEventoId(String eventoId);
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select n from Notificacion n where n.id = :id")
  java.util.Optional<Notificacion> findParaActualizar(String id);
  @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @org.springframework.data.jpa.repository.Query("select n from Notificacion n where n.estadoEnvio = 'PENDIENTE' and n.proximoIntento <= :ahora order by n.proximoIntento, n.id")
  List<Notificacion> pendientes(java.time.Instant ahora, org.springframework.data.domain.Pageable pagina);
}
