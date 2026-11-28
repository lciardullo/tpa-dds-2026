package ar.edu.utn.frba.service.Donante.imp;

import ar.edu.utn.frba.client.notificacion.NotificacionClient;
import ar.edu.utn.frba.client.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.MetricaPeriodoDonante;
import ar.edu.utn.frba.domain.Periodo;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.insignia.InsigniaObtenida;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.mision.Mision;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import ar.edu.utn.frba.event.DonanteIncentivoEvent;
import ar.edu.utn.frba.event.IncentivoPublisher;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.repository.DonanteRepository;
import ar.edu.utn.frba.repository.MetricaPeriodoDonanteRepository;
import ar.edu.utn.frba.repository.MisionRepository;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.repository.imp.MisionJpaRepository;
import ar.edu.utn.frba.service.Donante.DonanteService;
import ar.edu.utn.frba.service.publicacion.PublicacionAutomaticaService;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DonanteServiceImpl implements DonanteService {

    private static final Logger log = LoggerFactory.getLogger(DonanteServiceImpl.class);
    private final DonanteJpaRepository repository;
    private final MisionJpaRepository misionRepository;
    private final MetricaPeriodoDonanteRepository metricaPeriodoRepository;
    private final IncentivoPublisher incentivoPublisher;
    private final PublicacionAutomaticaService publicaciones;

    public DonanteServiceImpl(
        DonanteJpaRepository repository,
            MisionJpaRepository misionRepository,
            IncentivoPublisher incentivoPublisher,
           MetricaPeriodoDonanteRepository metricaPeriodoRepository,
           PublicacionAutomaticaService publicaciones
    ) {
        this.repository = repository;
        this.misionRepository = misionRepository;
        this.incentivoPublisher = incentivoPublisher;
        this.metricaPeriodoRepository= metricaPeriodoRepository;
        this.publicaciones = publicaciones;
    }

    @Transactional
    @Override
    public void procesarDonacion(DonacionProcesada donacion) {
        if (donacion.getEstado() != ar.edu.utn.frba.domain.enumeracion.EstadoDonacion.RECIBIDA_EXITOSAMENTE) return;
        Donante perfil =
                repository.buscarParaActualizar(
                        donacion.getDonanteId()
                ).orElse(new Donante());

        if (perfil.getDonanteId() == null) {
            perfil.setDonanteId(donacion.getDonanteId());
        }

        var categoriaAnterior = perfil.getCategoriaActual();
        asignarMisionesActivasFaltantes(perfil);
        perfil.recalcularCategoria();
        var misionActual = perfil.obtenerMisionActual();
        var insigniasNuevas = perfil.actualizarAnalitica(donacion);

        perfil.recalcularCategoria();
        boolean categoriaActualizada = categoriaAnterior != perfil.getCategoriaActual();

        guardarConPublicaciones(perfil, insigniasNuevas);
        registrarMetricaPeriodo(perfil, donacion);

        if (misionActual != null && misionActual.getEstado() == EstadoProgresoMision.COMPLETADA)
            incentivoPublisher.publicarMisionCumplida(toEvent(perfil, "DONANTE_MISION_CUMPLIDA"));

        if (categoriaActualizada) {
            incentivoPublisher.publicarCambioCategoria(
                    toEvent(perfil, "DONANTE_CAMBIO_CATEGORIA")
            );
        }

    }

    @Transactional
    @Override
    public boolean recalcularCategoria(Donante donante) {
        boolean categoriaActualizada = donante.recalcularCategoria();

//        repository.delete(donante);
        repository.save(donante);

        if (categoriaActualizada) {
            incentivoPublisher.publicarCambioCategoria(toEvent(donante, "DONANTE_CAMBIO_CATEGORIA"));
        }

        return categoriaActualizada;
    }

    @Transactional
    @Override
    public void verificarMisionesCompletadas(Donante donante){
        guardarConPublicaciones(donante, donante.verificarMisionesCompletadas());
    }

    private void guardarConPublicaciones(Donante donante, List<InsigniaObtenida> insigniasNuevas) {
        var insigniasNuevasIds = insigniasNuevas.stream()
                .map(obtenida -> obtenida.getInsignia().getId())
                .collect(Collectors.toSet());
        var perfilGuardado = repository.save(donante);
        if (!insigniasNuevas.isEmpty()) {
            repository.flush();
            publicaciones.encolar(perfilGuardado.getInsigniasObtenidas().stream()
                    .filter(obtenida -> insigniasNuevasIds.contains(obtenida.getInsignia().getId()))
                    .toList());
        }
    }

    @Transactional
    @Override
    public void sincronizarPerfil(UUID donanteId, String nombre, TipoDonante tipoDonante, MedioContacto medioPreferido) {
        Donante perfil = repository.findByDonanteId(donanteId).orElse(this.crearPerfilVacio());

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
        perfil.recalcularCategoria();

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
        progreso.setEstado(EstadoProgresoMision.BLOQUEADA);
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

    private UUID obtenerIdExterno(Donante donante) {
        return donante.getDonanteId();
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

    private void registrarMetricaPeriodo(Donante perfil, DonacionProcesada donacion) {
        LocalDate hoy = donacion.getFechaDonacion().toLocalDate();

        MetricaPeriodoDonante metrica = metricaPeriodoRepository
            .findByDonante_IdAndPeriodo_AnioAndPeriodo_Mes(perfil.getId(), hoy.getYear(), hoy.getMonthValue())
            .orElseGet(() -> {
                MetricaPeriodoDonante nueva = new MetricaPeriodoDonante();
                nueva.setDonante(perfil);
                nueva.setPeriodo(new Periodo(hoy.getYear(),hoy.getMonthValue()));
                nueva.setImpactoGenerado(BigDecimal.ZERO);
                return nueva;
            });

        metrica.setCantidadDonaciones(metrica.getCantidadDonaciones() + 1);
        metrica.setCantidadBienesDonados(metrica.getCantidadBienesDonados() + donacion.getCantidadBienes());
        metrica.setImpactoGenerado(metrica.getImpactoGenerado().add(donacion.getValorEstimado()));

        metricaPeriodoRepository.save(metrica);
    }

    private Donante crearPerfilVacio() {
        Donante nuevo = new Donante();
        nuevo.setCategoriaActual(CategoriaDonante.COLABORADOR);
        nuevo.setImpactoAcumulado(BigDecimal.ZERO);
        return nuevo;
    }
}

