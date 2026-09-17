package ar.edu.utn.frba.repositories.notificacion.Interface;

import ar.edu.utn.frba.domain.notificacion.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacionRepository extends JpaRepository<Notificacion, String> {
  List<Notificacion> findByDestinatarioId(String destinatarioId);
}