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
import java.util.UUID;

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
    @org.springframework.transaction.annotation.Transactional
    public List<MisionResponse> findMisionesByDonanteId(UUID donanteId) {
        Donante donante = getDonanteParaActualizar(donanteId);
        donante.recalcularCategoria();
        return donante.progresosOrdenados().stream().map(this::toResponse).toList();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public MisionResponse completarMisionDeUnDonante(UUID donanteId, Long misionId){
        Donante donante = getDonanteParaActualizar(donanteId);
        donante.recalcularCategoria();
        ProgresoMision progreso = donante.getProgresosMisiones().stream()
            .filter(p -> !p.getMision().isEliminada() && p.getMision().getId().equals(misionId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException(
                "No se encontro la mision con id " + misionId + " para el donante " + donanteId
            ));

        if (progreso.getEstado() == EstadoProgresoMision.COMPLETADA) {
            throw new BusinessException("La mision ya estaba completada");
        }
        if (progreso != donante.obtenerMisionActual())
            throw new BusinessException("La misión está bloqueada. Primero completá la misión actual.");

        progreso.setValorActual(progreso.getObjetivo());
        progreso.completar();
        donanteService.verificarMisionesCompletadas(donante);
        donanteService.recalcularCategoria(donante);
        incentivoPublisher.publicarMisionCumplida(toEvent(donante, "DONANTE_MISION_CUMPLIDA"));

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

    private Donante getDonanteParaActualizar(UUID donanteId) {
        return donanteRepository.buscarParaActualizar(donanteId)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donante con id " + donanteId));
    }

    private UUID obtenerIdExterno(Donante donante) {
        return donante.getDonanteId();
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
