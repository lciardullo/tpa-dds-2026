package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.client.notificacion.NotificacionClient;
import ar.edu.utn.frba.client.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.service.donanteService.Interface.DonanteService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Service
public class DonanteServiceImp implements DonanteService {

    private final DonanteRepository donanteRepository;
    private final NotificacionClient notificacionClient;


    public DonanteServiceImp(DonanteRepository donanteRepository, NotificacionClient notificacionClient) {
        this.donanteRepository = donanteRepository;
        this.notificacionClient = notificacionClient;
    }

    @Override
    public List<Donante> findAll() {
        return donanteRepository.findAll().stream().toList();
    }

    @Override
    public List<Donante> donantesSinInteraccionEnLosUltimos20Dias() {
        return this.findAll().stream()
                .filter(donante -> !tuvoInteraccionEnLosUltimosNDias(donante, 20))
                .toList();
    }

    private Boolean tuvoInteraccionEnLosUltimosNDias(Donante donante, int nDias) {
        Date ultimaInteraccion = donante.getUltimaInteraccion();

        if (ultimaInteraccion == null) {
            return false;
        }

        Instant haceNDias = Instant.now().minus(nDias, ChronoUnit.DAYS);

        return ultimaInteraccion.toInstant().isAfter(haceNDias);
    }

    @Override
    public void notificarDonanteSinInteraccion(Donante donante) {
        notificacionClient.crearNotificacion(toNotificationRequest(donante));
    }

    private NotificationCreateRequest toNotificationRequest(Donante donante) {
        MedioContacto medioContacto = getMedioContactoNotificacion(donante);

        return new NotificationCreateRequest(
                donante.getId().toString(),
                donante.getNombre(),
                medioContacto,
                "DONANTE_SIN_INTERACCION",
                null
        );
    }

    private MedioContacto getMedioContactoNotificacion(Donante donante) {
        if (donante.getMedioPreferido() != null) {
            return donante.getMedioPreferido();
        }

        throw new BusinessException("El donante no tiene un medio de contacto para notificaciones");
    }



}
