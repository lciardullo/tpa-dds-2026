package ar.edu.utn.frba.repositories.destinatario.Interface;

import ar.edu.utn.frba.domain.notificacion.Destinatario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DestinatarioRepository extends JpaRepository<Destinatario, String> {
  Optional<Destinatario> findByIdExterno(String idExterno);
}