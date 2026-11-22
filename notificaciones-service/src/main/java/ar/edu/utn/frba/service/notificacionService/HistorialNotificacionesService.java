package ar.edu.utn.frba.service.notificacionService;

import ar.edu.utn.frba.dtos.notificacion.NotificationDTO;
import ar.edu.utn.frba.repositories.notificacion.Interface.NotificacionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
@Transactional(readOnly = true)
public class HistorialNotificacionesService {
    private final NotificacionRepository repository;

    public HistorialNotificacionesService(NotificacionRepository repository) {
        this.repository = repository;
    }

    public Slice<NotificationDTO> pagina(String idExterno, int pagina, int tamanio) {
        return repository.findByDestinatario_IdExternoOrderByFechaCreacionDescIdDesc(idExterno,
                PageRequest.of(Math.max(0, pagina), Math.clamp(tamanio, 1, 100))).map(NotificationDTO::from);
    }

    public int sinLeer(String idExterno) {
        return repository.countByDestinatario_IdExternoAndLeidaFalse(idExterno);
    }

    @Transactional
    public void marcarLeidas(String idExterno) {
        repository.marcarLeidas(idExterno, new Date());
    }
}
