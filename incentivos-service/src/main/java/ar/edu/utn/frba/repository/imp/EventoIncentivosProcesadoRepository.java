package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.event.EventoIncentivosProcesado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface EventoIncentivosProcesadoRepository extends JpaRepository<EventoIncentivosProcesado, UUID> {
}
