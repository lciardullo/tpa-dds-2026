package ar.edu.utn.frba.service.Donante.imp;

import ar.edu.utn.frba.client.notificacion.NotificacionClient;
import ar.edu.utn.frba.client.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.mision.Mision;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import ar.edu.utn.frba.event.DonanteIncentivoEvent;
import ar.edu.utn.frba.event.IncentivoPublisher;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.MisionRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.repository.imp.MisionJpaRepository;
import ar.edu.utn.frba.service.Donante.DonanteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class DonanteServiceImpl implements DonanteService {

    private static final Logger log = LoggerFactory.getLogger(DonanteServiceImpl.class);
    private final DonanteJpaRepository repository;
    private final MisionJpaRepository misionRepository;
    private final IncentivoPublisher incentivoPublisher;

    public DonanteServiceImpl(
        DonanteJpaRepository repository,
            MisionJpaRepository misionRepository,
            IncentivoPublisher incentivoPublisher
    ) {
        this.repository = repository;
        this.misionRepository = misionRepository;
        this.incentivoPublisher = incentivoPublisher;
    }

    @Async
    @Override
    public void procesarDonacion(DonacionProcesada donacion) {

        Donante perfil =
                repository.findByDonanteId(
                        donacion.getDonanteId()
                ).orElse(new Donante());

        if (perfil.getDonanteId() == null) {
            perfil.setDonanteId(donacion.getDonanteId());
        }

        perfil.actualizarAnalitica(donacion);

        boolean categoriaActualizada =
                perfil.recalcularCategoria();

        repository.save(perfil);

        if (categoriaActualizada) {
            incentivoPublisher.publicarCambioCategoria(
                    toEvent(perfil, "DONANTE_CAMBIO_CATEGORIA")
            );
        }

        System.out.println(
                "Analitica actualizada correctamente"
        );

        System.out.println(
                "Notificando mision cumplida..."
        );

        System.out.println(
                "Publicando insignia en red social..."
        );
    }

    @Override
    public boolean recalcularCategoria(Donante donante) {
        boolean categoriaActualizada = donante.recalcularCategoria();

//        repository.delete(donante);
        repository.save(donante);

        if (categoriaActualizada) {
            try {
                incentivoPublisher.publicarCambioCategoria(
                    toEvent(donante, "DONANTE_CAMBIO_CATEGORIA")
                );
            } catch (Exception e) {
                log.warn("No se pudo publicar cambio de categoria para donante {}: {}",
                    donante.getDonanteId(), e.getMessage());
            }
        }

        return categoriaActualizada;
    }

    @Override
    public void verificarMisionesCompletadas(Donante donante){
        donante.verificarMisionesCompletadas();
//        repository.delete(donante);
        repository.save(donante);
    }

    @Override
    public void sincronizarPerfil(Long donanteId, String nombre, TipoDonante tipoDonante, MedioContacto medioPreferido) {
        Donante perfil = repository.findByDonanteId(donanteId).orElse(new Donante());

        perfil.setDonanteId(donanteId);
        perfil.setNombre(nombre);
        perfil.setTipoDonante(tipoDonante);
        perfil.setMedioPreferido(medioPreferido);

        if (perfil.getCategoriaActual() == null) {
            perfil.setCategoriaActual(CategoriaDonante.COLABORADOR);
        }
        if (perfil.getImpactoAcumulado() == null) {
            perfil.setImpactoAcumulado(BigDecimal.ZERO);
        }
        asignarMisionesActivasFaltantes(perfil);

        repository.save(perfil);
    }

    private void asignarMisionesActivasFaltantes(Donante perfil) {
        misionRepository.findAll().stream()
                .filter(mision -> Boolean.TRUE.equals(mision.getActiva()))
                .filter(mision -> !donanteYaTieneMision(perfil, mision))
                .map(this::crearProgresoInicial)
                .forEach(perfil::agregarProgresoMision);
    }

    private boolean donanteYaTieneMision(Donante perfil, Mision mision) {
        return perfil.getProgresosMisiones().stream()
                .map(ProgresoMision::getMision)
                .anyMatch(misionExistente -> misionExistente != null && misionExistente.getId().equals(mision.getId()));
    }

    private ProgresoMision crearProgresoInicial(Mision mision) {
        ProgresoMision progreso = new ProgresoMision();
        progreso.setMision(mision);
        progreso.setValorActual(0);
        progreso.setObjetivo(mision.getObjetivo());
        progreso.setEstado(EstadoProgresoMision.EN_PROGRESO);
        progreso.setIniciadaEn(LocalDateTime.now());
        return progreso;
    }

    private NotificationCreateRequest
    toNotificationRequest(Donante donante) {

        MedioContacto medioContacto =
                getMedioContactoNotificacion(donante);

        return new NotificationCreateRequest(
                obtenerIdExterno(donante).toString(),
                donante.getNombre(),
                medioContacto,
                "DONANTE_CAMBIO_CATEGORIA",
                null
        );
    }

    private MedioContacto
    getMedioContactoNotificacion(Donante donante) {

        if (donante.getMedioPreferido() != null) {
            return donante.getMedioPreferido();
        }

        throw new BusinessException(
                "El donante no tiene un medio de contacto para notificaciones"
        );
    }

    private Long obtenerIdExterno(Donante donante) {
        return donante.getDonanteId() != null ? donante.getDonanteId() : donante.getId();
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
