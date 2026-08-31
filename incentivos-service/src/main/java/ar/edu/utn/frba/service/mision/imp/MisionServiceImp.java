package ar.edu.utn.frba.service.mision.imp;

import ar.edu.utn.frba.client.notificacion.NotificacionClient;
import ar.edu.utn.frba.client.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import ar.edu.utn.frba.dto.response.MisionResponse;
import ar.edu.utn.frba.event.DonanteIncentivoEvent;
import ar.edu.utn.frba.event.IncentivoPublisher;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.service.mision.MisionService;
import ar.edu.utn.frba.service.Donante.DonanteService;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MisionServiceImp implements MisionService {

    private static final Logger log = (Logger) LoggerFactory.getLogger(MisionServiceImp.class);
    private final DonanteJpaRepository donanteRepository;
    private final DonanteService donanteService;
    private final IncentivoPublisher incentivoPublisher;

    public MisionServiceImp(DonanteJpaRepository repository, DonanteService donanteService, IncentivoPublisher incentivoPublisher) {
        this.donanteRepository = repository;
        this.donanteService = donanteService;
        this.incentivoPublisher = incentivoPublisher;
    }

    @Override
    public List<MisionResponse> findMisionesByDonanteId(Long donanteId) {
        Donante donante = getDonanteOrThrow(donanteId);
        return donante.getProgresosMisiones().stream().map(this::toResponse).toList();
    }

    @Override
    public MisionResponse completarMisionDeUnDonante(Long donanteId, Long misionId){
        Donante donante = getDonanteOrThrow(donanteId);
        ProgresoMision progreso = donante.getProgresosMisiones().stream()
            .filter(p -> p.getMision().getId().equals(misionId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException(
                "No se encontro la mision con id " + misionId + " para el donante " + donanteId
            ));

        if (progreso.getEstado() == EstadoProgresoMision.COMPLETADA) {
            throw new BusinessException("La mision ya estaba completada");
        }

        progreso.completar();
        donanteService.verificarMisionesCompletadas(donante);
        donanteService.recalcularCategoria(donante);
        incentivoPublisher.publicarMisionCumplida(toEvent(donante, "DONANTE_MISION_CUMPLIDA"));

        try {
            incentivoPublisher.publicarMisionCumplida(toEvent(donante, "DONANTE_MISION_CUMPLIDA"));
        } catch (Exception e) {
            log.warn("No se pudo publicar el evento de misión cumplida para donante {}: {}",
                donanteId, e.getMessage());
        }

        return toResponse(progreso);
    }


    private NotificationCreateRequest toNotificationRequest(Donante donante) {
        MedioContacto medioContacto = getMedioContactoNotificacion(donante);

        return new NotificationCreateRequest(
            obtenerIdExterno(donante).toString(),
            donante.getNombre(),
            medioContacto,
            "DONANTE_MISION_CUMPLIDA",
            null
        );
    }

    private MedioContacto getMedioContactoNotificacion(Donante donante) {
        if (donante.getMedioPreferido() != null) {
            return donante.getMedioPreferido();
        }

        throw new BusinessException("El donante no tiene un medio de contacto para notificaciones");
    }

    private Donante getDonanteOrThrow(Long donanteId) {
        return this.donanteRepository.findByDonanteId(donanteId).orElseThrow(()
            -> new ResourceNotFoundException("No se encontro donante con id " + donanteId));
    }

    private Long obtenerIdExterno(Donante donante) {
        return donante.getDonanteId() != null ? donante.getDonanteId() : donante.getId();
    }

    private MisionResponse toResponse(ProgresoMision progreso) {
        return new MisionResponse(
            progreso.getMision().getId(),
            progreso.getMision().getNombre(),
            progreso.getMision().getDescripcion(),
            progreso.getValorActual(),
            progreso.getObjetivo(),
            progreso.getEstado().name()
        );
    }

    private DonanteIncentivoEvent toEvent(Donante donante, String tipo) {
        MedioContacto medioContacto = getMedioContactoNotificacion(donante);

        return new DonanteIncentivoEvent(
                obtenerIdExterno(donante).toString(),
                donante.getNombre(),
                medioContacto,
                tipo,
                null
        );
    }
}
