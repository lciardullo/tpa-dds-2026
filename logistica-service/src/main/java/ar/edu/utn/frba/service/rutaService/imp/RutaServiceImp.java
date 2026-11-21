package ar.edu.utn.frba.service.rutaService.imp;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.Donacion;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dtos.chofer.ChoferResponse;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.entrega.DonacionResponse;
import ar.edu.utn.frba.dtos.entrega.DonanteResponse;
import ar.edu.utn.frba.dtos.entrega.EntregaRequest;
import ar.edu.utn.frba.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dtos.entrega.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.ruta.EntregaExitosaRequest;
import ar.edu.utn.frba.dtos.ruta.EntregaFallidaRequest;
import ar.edu.utn.frba.dtos.ruta.EntregaNoRecibidaRequest;
import ar.edu.utn.frba.dtos.ruta.ActualizarEntregaRequest;
import ar.edu.utn.frba.dtos.ruta.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.dtos.ruta.RutaCreateRequest;
import ar.edu.utn.frba.dtos.ruta.RutaResponse;
import ar.edu.utn.frba.dtos.ruta.RutaUpdateRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.camion.Interface.CamionRepository;
import ar.edu.utn.frba.repositories.chofer.Interface.ChoferRepository;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import ar.edu.utn.frba.service.rutaService.Interface.RutaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class RutaServiceImp implements RutaService {

    private static final Logger log = LoggerFactory.getLogger(RutaServiceImp.class);

    private final RutaRepository rutaRepository;
    private final CamionRepository camionRepository;
    private final ChoferRepository choferRepository;
    private final EntregaRepository entregaRepository;
    private final DonacionesAdapter donacionesAdapter;
    private final DonacionesAdapterMapper donacionesAdapterMapper;
    private final String trackingBaseUrl;

    public RutaServiceImp(RutaRepository rutaRepository,
                           CamionRepository camionRepository,
                           ChoferRepository choferRepository,
                           EntregaRepository entregaRepository,
                          DonacionesAdapter donacionesAdapter,
                          DonacionesAdapterMapper donacionesAdapterMapper,
                          @Value("${services.logistica.tracking-base-url}") String trackingBaseUrl) {
        this.rutaRepository = rutaRepository;
        this.camionRepository = camionRepository;
        this.choferRepository = choferRepository;
        this.entregaRepository = entregaRepository;
        this.donacionesAdapter = donacionesAdapter;
        this.donacionesAdapterMapper = donacionesAdapterMapper;
        this.trackingBaseUrl = trackingBaseUrl;
    }

    @Override
    public List<RutaResponse> findAllRutas() {
        return rutaRepository.findAllRutas().stream().map(this::toRutaResponse).toList();
    }

    @Override
    public RutaResponse findRutaById(Long id) {
        return toRutaResponse(getRutaOrThrow(id));
    }

    @Override
    public RutaResponse createRuta(RutaCreateRequest request) {
        validateRutaCreateRequest(request);
        Camion camion = getCamionDisponibleOrThrow(request.camionId());
        Chofer chofer = getChoferDisponibleOrThrow(request.choferId());
        RutaPlanificada rutaPlanificada = new RutaPlanificada(camion, toEntregas(request.entregas()));
        rutaPlanificada.setDescripcion(request.descripcion());
        rutaPlanificada.setChofer(chofer);
        return toRutaResponse(rutaRepository.saveRuta(rutaPlanificada));
    }

    @Override
    public RutaResponse updateRuta(RutaUpdateRequest request) {
        validateRutaUpdateRequest(request);
        RutaPlanificada rutaPlanificada = getRutaOrThrow(request.id());
        if (rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)) {
            throw new BusinessException("No se puede modificar una ruta en curso");
        }

        Camion camion = getCamionDisponibleParaRutaOrThrow(request.camionId(), rutaPlanificada.getId());
        Chofer chofer = getChoferDisponibleParaRutaOrThrow(request.choferId(), rutaPlanificada.getId());

        rutaPlanificada.setDescripcion(request.descripcion());
        rutaPlanificada.setCamion(camion);
        rutaPlanificada.setChofer(chofer);
        rutaPlanificada.setEntregas(toEntregas(request.entregas()));
        return toRutaResponse(rutaRepository.saveRuta(rutaPlanificada));
    }

    @Override
    public void deleteRutaById(Long id) {
        RutaPlanificada rutaPlanificada = getRutaOrThrow(id);
        if (rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)) {
            throw new BusinessException("No se puede eliminar una ruta en curso");
        }
        rutaRepository.deleteRuta(rutaPlanificada);
    }

    @Override
    public RutaResponse asignarChofer(Long rutaId, Long choferId) {
        RutaPlanificada ruta = getRutaOrThrow(rutaId);
        if (ruta.getEstado() != EstadoRuta.PENDIENTE) {
            throw new BusinessException("Solo se puede cambiar el chofer antes de iniciar la ruta");
        }
        if (choferId == null) throw new BusinessException("Selecciona un chofer");
        ruta.setChofer(getChoferDisponibleParaRutaOrThrow(choferId, rutaId));
        return toRutaResponse(rutaRepository.saveRuta(ruta));
    }

    @Override
    public RutaResponse iniciarRuta(Long id) {
        RutaPlanificada rutaPlanificada = getRutaOrThrow(id);
        if (!rutaPlanificada.getEstado().equals(EstadoRuta.PENDIENTE)) {
            throw new BusinessException("Solo se puede iniciar una ruta pendiente");
        }

        getCamionDisponibleOrThrow(rutaPlanificada.getCamion().getId());
        getChoferDisponibleOrThrow(rutaPlanificada.getChofer().getId());
        rutaPlanificada.iniciar();
        rutaPlanificada.getEntregas().forEach(entrega -> entrega.setEstado(EstadoEntrega.EN_RUTA));
        rutaPlanificada.getEntregas().forEach(entrega ->
                entrega.registrarEstadoDonacion("En Traslado", "Seguimiento en tiempo real: " + buildTrackingLink(rutaPlanificada.getId()))
        );
        rutaRepository.saveRuta(rutaPlanificada);
        return toRutaResponse(rutaPlanificada);
    }

    @Override
    public RutaResponse finalizarRuta(Long id) {
        RutaPlanificada rutaPlanificada = getRutaOrThrow(id);
        if (!rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)) {
            throw new BusinessException("Solo se puede finalizar una ruta en curso");
        }
        if (rutaPlanificada.tieneEntregasActivas()) {
            throw new BusinessException("No se puede finalizar una ruta con entregas pendientes o en ruta");
        }
        rutaPlanificada.finalizar();
        return toRutaResponse(rutaRepository.saveRuta(rutaPlanificada));
    }

    @Override
    public RutaResponse actualizarEstadoRuta(Long id, ActualizarEstadoRutaRequest request) {
        if (request == null) {
            throw solicitudInvalida("El body de actualización del estado de la ruta es obligatorio");
        }
        if (request.accion() == null) {
            throw solicitudInvalida("La acción de la ruta es obligatoria");
        }

        return switch (request.accion()) {
            case INICIAR -> iniciarRuta(id);
            case FINALIZAR -> finalizarRuta(id);
        };
    }

    @Override
    public RutaResponse actualizarEntrega(Long rutaId, Long entregaId, ActualizarEntregaRequest request) {
        if (request == null) {
            throw solicitudInvalida("El body de actualización de la entrega es obligatorio");
        }
        if (request.accion() == null) {
            throw solicitudInvalida("La acción de la entrega es obligatoria");
        }

        return switch (request.accion()) {
            case RESOLVER_EN_DEPOSITO -> resolverRevision(rutaId, entregaId, EstadoEntrega.EN_DEPOSITO, request.motivo());
            case RESOLVER_ASIGNADA -> resolverRevision(rutaId, entregaId, EstadoEntrega.REPLANIFICABLE, request.motivo());
            case RESOLVER_ENTREGADA -> resolverRevision(rutaId, entregaId, EstadoEntrega.ENTREGADA, request.motivo());
            case CONFIRMAR_RECEPCION -> confirmarRecepcion(rutaId, entregaId,
                    new EntregaExitosaRequest(request.comprobanteUrl(), request.fotos(), request.fotosPublicas()));
            case CONFIRMAR -> confirmarEntregaExitosa(
                    rutaId,
                    entregaId,
                    new EntregaExitosaRequest(request.comprobanteUrl(), request.fotos(), request.fotosPublicas())
            );
            case FALLAR -> {
                if (request.motivo() == null || request.motivo().isBlank()) {
                    throw solicitudInvalida("El motivo es obligatorio para la acción FALLAR");
                }
                if (request.replanificable() == null) {
                    throw solicitudInvalida("El campo replanificable es obligatorio para la acción FALLAR");
                }
                yield registrarEntregaFallida(
                        rutaId,
                        entregaId,
                        new EntregaFallidaRequest(request.motivo(), request.replanificable())
                );
            }
            case NO_RECIBIDA -> {
                if (request.motivo() == null || request.motivo().isBlank()) {
                    throw solicitudInvalida("El motivo es obligatorio para la acción NO_RECIBIDA");
                }
                yield marcarEntregaNoRecibida(rutaId, entregaId, new EntregaNoRecibidaRequest(request.motivo()));
            }
            case VOLVER_A_PENDIENTE -> volverEntregaAPendiente(rutaId, entregaId);
        };
    }

    @Override
    public RutaResponse confirmarEntregaExitosa(Long rutaId, Long entregaId, EntregaExitosaRequest request) {
        RutaPlanificada rutaPlanificada = getRutaEnCursoOrThrow(rutaId);
        Entrega entrega = getEntregaOrThrow(rutaPlanificada, entregaId);
        if (entrega.getEstado() == EstadoEntrega.EN_REVISION || entrega.getEstado() == EstadoEntrega.NO_RECIBIDA)
            throw new BusinessException("La entrega requiere resolución de administración");

        if (entrega.getEstado() == EstadoEntrega.ENTREGADA) {
            throw new BusinessException("La entrega ya fue marcada como exitosa");
        }
        if (entrega.getEstado() == EstadoEntrega.FALLIDA || entrega.getEstado() == EstadoEntrega.REPLANIFICABLE) {
            throw new BusinessException("No se puede marcar como exitosa una entrega fallida");
        }

        aplicarComprobante(entrega, request);
        entrega.setEstado(EstadoEntrega.ENTREGADA);
        entrega.setFechaEntrega(LocalDateTime.now());
        entrega.setMotivoFallida(null);
        entrega.setReplanificable(false);
        entrega.registrarEstadoDonacion("Entregada", buildComprobanteDetalle(entrega, rutaPlanificada.getCamion()));
        rutaRepository.saveRuta(rutaPlanificada);
        return toRutaResponse(rutaPlanificada);
    }

    private RutaResponse confirmarRecepcion(Long rutaId, Long entregaId, EntregaExitosaRequest request) {
        RutaPlanificada ruta = getRutaOrThrow(rutaId);
        Entrega entrega = getEntregaOrThrow(ruta, entregaId);
        if (entrega.isRecepcionConfirmada()) return toRutaResponse(ruta);
        if (entrega.getEstado() == EstadoEntrega.EN_RUTA && ruta.getEstado() == EstadoRuta.EN_CURSO) {
            // La entidad también puede confirmar al recibir, antes de que lo registre el chofer.
            aplicarComprobante(entrega, request);
            entrega.setEstado(EstadoEntrega.ENTREGADA);
            entrega.setFechaEntrega(LocalDateTime.now());
            entrega.setMotivoFallida(null);
            entrega.setReplanificable(false);
            entrega.registrarEstadoDonacion("Entregada", buildComprobanteDetalle(entrega, ruta.getCamion()));
        } else if (entrega.getEstado() == EstadoEntrega.ENTREGADA) {
            if (request.fotos() != null && !request.fotos().isEmpty()) aplicarComprobante(entrega, request);
        }
        entrega.confirmarRecepcion();
        rutaRepository.saveRuta(ruta);
        return toRutaResponse(ruta);
    }

    private void aplicarComprobante(Entrega entrega, EntregaExitosaRequest request) {
        var fotos = request == null || request.fotos() == null ? List.<String>of() : request.fotos();
        if (fotos.size() > 4 || fotos.stream().anyMatch(f -> f == null || !f.matches("/imagenes/[0-9a-f-]{36}\\.(jpg|png)")))
            throw new BusinessException("Adjuntá hasta 4 fotos cargadas mediante el formulario de recepción.");
        entrega.setFotos(new java.util.ArrayList<>(fotos));
        entrega.setFotosPublicas(!fotos.isEmpty() && request != null && Boolean.TRUE.equals(request.fotosPublicas()));
        entrega.setComprobanteUrl(request != null && request.comprobanteUrl() != null && !request.comprobanteUrl().isBlank()
                ? request.comprobanteUrl() : fotos.isEmpty() ? null : fotos.getFirst());
    }

    private BusinessException solicitudInvalida(String mensaje) {
        log.error("Solicitud inválida para actualizar una entrega: {}", mensaje);
        return new BusinessException(mensaje);
    }

    @Override
    public RutaResponse registrarEntregaFallida(Long rutaId, Long entregaId, EntregaFallidaRequest request) {
        RutaPlanificada rutaPlanificada = getRutaEnCursoOrThrow(rutaId);
        Entrega entrega = getEntregaOrThrow(rutaPlanificada, entregaId);
        if (entrega.getEstado() == EstadoEntrega.EN_REVISION)
            throw new BusinessException("La entrega requiere resolución de administración");

        if (request == null || request.motivo() == null || request.motivo().isBlank()) {
            throw new BusinessException("El motivo de la entrega fallida es obligatorio");
        }
        if (entrega.getEstado() == EstadoEntrega.ENTREGADA) {
            throw new BusinessException("No se puede marcar como fallida una entrega ya entregada");
        }

        entrega.setEstado(request.replanificable() ? EstadoEntrega.REPLANIFICABLE : EstadoEntrega.FALLIDA);
        entrega.setFechaEntrega(null);
        entrega.setMotivoFallida(request.motivo());
        entrega.setReplanificable(request.replanificable());
        entrega.registrarEstadoDonacion("Entrega Fallida", "Motivo: " + request.motivo() + ". Replanificable: " + request.replanificable());
        rutaRepository.saveRuta(rutaPlanificada);
        return toRutaResponse(rutaPlanificada);
    }

    @Override
    public RutaResponse marcarEntregaNoRecibida(Long rutaId, Long entregaId, EntregaNoRecibidaRequest request) {
        RutaPlanificada rutaPlanificada = getRutaOrThrow(rutaId);

        if (request == null) {
            throw new BusinessException("El body de la entrega no recibida es obligatorio");
        }

        rutaPlanificada.marcarEntregaComoNoRecibida(entregaId, request.motivo());
        return toRutaResponse(rutaRepository.saveRuta(rutaPlanificada));
    }

    private RutaResponse resolverRevision(Long rutaId, Long entregaId, EstadoEntrega destino, String motivo) {
        var ruta = getRutaOrThrow(rutaId);
        var entrega = getEntregaOrThrow(ruta, entregaId);
        entrega.resolverRevision(destino, motivo);
        rutaRepository.saveRuta(ruta);
        return toRutaResponse(ruta);
    }

    @Override
    public RutaResponse volverEntregaAPendiente(Long rutaId, Long entregaId) {
        RutaPlanificada rutaPlanificada = getRutaOrThrow(rutaId);
        Entrega entrega = getEntregaOrThrow(rutaPlanificada, entregaId);
        rutaPlanificada.volverEntregaAPendiente(entregaId);
        entrega.registrarEstadoDonacion("Asignada");
        entregaRepository.save(entrega);

        rutaPlanificada.quitarEntrega(entregaId);
        if (rutaPlanificada.noTieneEntregas()) {
            rutaRepository.deleteRuta(rutaPlanificada);
            return toRutaResponse(rutaPlanificada);
        }
        return toRutaResponse(rutaRepository.saveRuta(rutaPlanificada));
    }

    private RutaPlanificada getRutaOrThrow(Long id) {
        return rutaRepository.findRutaById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro ruta con id " + id));
    }

    private RutaPlanificada getRutaEnCursoOrThrow(Long id) {
        RutaPlanificada rutaPlanificada = getRutaOrThrow(id);
        if (!rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)) {
            throw new BusinessException("La ruta debe estar en curso");
        }
        return rutaPlanificada;
    }

    private Entrega getEntregaOrThrow(RutaPlanificada rutaPlanificada, Long entregaId) {
        return rutaPlanificada.getEntregas().stream()
                .filter(entrega -> entrega.getId() != null && entrega.getId().equals(entregaId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro entrega con id " + entregaId + " en la ruta " + rutaPlanificada.getId()));
    }

    private Camion getCamionOrThrow(Long id) {
        return camionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro camion con id " + id));
    }

    private Camion getCamionActivoOrThrow(Long id) {
        Camion camion = getCamionOrThrow(id);
        if (!camion.isActivo()) {
            throw new BusinessException("El camion seleccionado se encuentra inactivo");
        }
        return camion;
    }

    private Camion getCamionDisponibleOrThrow(Long id) {
        Camion camion = getCamionActivoOrThrow(id);
        if (rutaRepository.existsRutaActivaByCamionId(id)) {
            throw new BusinessException("El camion seleccionado ya tiene una ruta en curso");
        }
        return camion;
    }

    private Camion getCamionDisponibleParaRutaOrThrow(Long camionId, Long rutaId) {
        Camion camion = getCamionActivoOrThrow(camionId);
        boolean ocupado = rutaRepository.findAllRutas().stream()
                .anyMatch(rutaPlanificada -> !rutaPlanificada.getId().equals(rutaId)
                        && rutaPlanificada.getCamion() != null
                        && rutaPlanificada.getCamion().getId().equals(camionId)
                        && rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO));
        if (ocupado) {
            throw new BusinessException("El camion seleccionado ya tiene una ruta en curso");
        }
        return camion;
    }

    private Chofer getChoferOrThrow(Long id) {
        return choferRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro chofer con id " + id));
    }

    private Chofer getChoferActivoOrThrow(Long id) {
        Chofer chofer = getChoferOrThrow(id);
        if (!chofer.isActivo()) {
            throw new BusinessException("El chofer seleccionado se encuentra inactivo");
        }
        return chofer;
    }

    private Chofer getChoferDisponibleOrThrow(Long id) {
        Chofer chofer = getChoferActivoOrThrow(id);
        if (rutaRepository.existsRutaActivaByChoferId(id)) {
            throw new BusinessException("El chofer seleccionado ya tiene una ruta en curso");
        }
        return chofer;
    }

    private Chofer getChoferDisponibleParaRutaOrThrow(Long choferId, Long rutaId) {
        Chofer chofer = getChoferActivoOrThrow(choferId);
        boolean ocupado = rutaRepository.findAllRutas().stream()
                .anyMatch(rutaPlanificada -> !rutaPlanificada.getId().equals(rutaId)
                        && rutaPlanificada.getChofer() != null
                        && rutaPlanificada.getChofer().getId().equals(choferId)
                        && rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO));
        if (ocupado) {
            throw new BusinessException("El chofer seleccionado ya tiene una ruta en curso");
        }
        return chofer;
    }

    private List<Entrega> toEntregas(List<EntregaRequest> requests) {
        if (requests == null) {
            return List.of();
        }
        return requests.stream().map(this::toEntrega).toList();
    }

    private Entrega toEntrega(EntregaRequest request) {
        return new Entrega(
                null,
                request.entidadBeneficiaria().id().toString(),
                request.donacion().id().toString(),
                toDireccion(request.direccion()),
                request.pesoKg(),
                request.volumenM3(),
                EstadoEntrega.PENDIENTE,
                null,
                null,
                false
        );
    }

    private Direccion toDireccion(DireccionRequest request) {
        return new Direccion(
            request.calle(),
            request.numero(),
            request.ciudad(),
            request.provincia(),
            request.latitud(),
            request.longitud()
        );
    }

    private RutaResponse toRutaResponse(RutaPlanificada rutaPlanificada) {
        return new RutaResponse(
                rutaPlanificada.getId(),
                rutaPlanificada.getDescripcion(),
                toCamionResponse(rutaPlanificada.getCamion()),
                toChoferResponse(rutaPlanificada.getChofer()),
                rutaPlanificada.getEntregas().stream().map(this::toEntregaResponse).toList(),
                rutaPlanificada.getEstado(),
                rutaPlanificada.getFechaInicio(),
                rutaPlanificada.getFechaFin()
        );
    }

    private EntregaResponse toEntregaResponse(Entrega entrega) {
        EntidadBeneficiariaResponse entidadBeneficiaria;
        DonacionResponse donacion;
        try {
            entidadBeneficiaria = donacionesAdapterMapper.toEntidadBeneficiariaResponse(
                    donacionesAdapter.obtenerEntidadBeneficiaria(parseId(entrega.getIdEntidadBeneficiaria(), "entidad beneficiaria"))
            );
            donacion = donacionesAdapterMapper.toDonacionResponse(
                    donacionesAdapter.obtenerDonacion(parseId(entrega.getIdDonacion(), "donacion"))
            );
            if (entrega.getIdDonacionSegmentada() != null) {
                var segmento = donacionesAdapter.obtenerDonacionSegmentada(
                        parseId(entrega.getIdDonacionSegmentada(), "donacion segmentada")
                );
                if (segmento.bienDonado() != null && segmento.bienDonado().descripcion() != null) {
                    donacion = new DonacionResponse(donacion.id(), segmento.bienDonado().descripcion(), donacion.donante());
                }
            }
        } catch (RuntimeException e) {
            log.error("No se pudieron completar los datos de Donaciones para la entrega {}", entrega.getId());
            entidadBeneficiaria = new EntidadBeneficiariaResponse(parseId(entrega.getIdEntidadBeneficiaria(), "entidad"), "Entidad", null, List.of(), null);
            donacion = new DonacionResponse(parseId(entrega.getIdDonacion(), "donacion"), "Donación", null);
        }
        return new EntregaResponse(
                entrega.getId(),
                toDireccionResponse(entrega.getDireccion()),
                entrega.getPesoKg(),
                entrega.getVolumenM3(),
                entrega.getEstado(),
                entrega.getFechaEntrega(),
                entrega.isReplanificable(),
                entidadBeneficiaria,
                donacion,
                entrega.getIdDonacionSegmentada() == null ? null
                        : parseId(entrega.getIdDonacionSegmentada(), "donacion segmentada"),
                entrega.getFotos() == null ? List.of() : entrega.getFotos(), entrega.isFotosPublicas(), entrega.getComprobanteUrl(),
                entrega.isRecepcionConfirmada(), entrega.getMotivoFallida()
        );
    }

    private CamionResponse toCamionResponse(Camion camion) {
        return new CamionResponse(
                camion.getId(),
                camion.getPatente(),
                camion.getCapacidadVolumenM3(),
                camion.getAlturaM(),
                camion.getCapacidadCargaKg(),
                camion.isActivo()
        );
    }

    private ChoferResponse toChoferResponse(Chofer chofer) {
        return new ChoferResponse(
                chofer.getId(),
                chofer.getNombre(),
                chofer.getApellido(),
                chofer.getDni(),
                chofer.getTelefono(),
                chofer.isActivo()
        );
    }

    private DireccionResponse toDireccionResponse(Direccion direccion) {
        return new DireccionResponse(
                direccion.getCalle(),
                direccion.getNumero(),
                direccion.getCiudad(),
                direccion.getProvincia()
        );
    }

    private Long parseId(String rawId, String tipo) {
        try {
            return Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            throw new BusinessException("El id de " + tipo + " no es valido");
        }
    }

    private String buildTrackingLink(Long rutaId) {
        return trackingBaseUrl.endsWith("/")
                ? trackingBaseUrl + rutaId + "/seguimiento"
                : trackingBaseUrl + "/" + rutaId + "/seguimiento";
    }

    private String buildComprobanteDetalle(Entrega entrega, Camion camion) {
        String fechaHora = entrega.getFechaEntrega().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        String portal = trackingBaseUrl.replaceFirst("/rutas/?$", "");
        String comprobante = portal + "/donante/donaciones#donacion-" + entrega.getIdDonacionSegmentada();
        return "Fecha y hora: " + fechaHora + ". Camion: " + camion.getPatente() + ". Comprobante: " + comprobante;
    }

    private void validateRutaCreateRequest(RutaCreateRequest request) {
        if (request == null) throw new BusinessException("El body de la ruta es obligatorio");
        if (request.descripcion() == null || request.descripcion().isBlank()) {
            throw new BusinessException("La descripcion de la ruta es obligatoria");
        }
        if (request.camionId() == null) {
            throw new BusinessException("El camion de la ruta es obligatorio");
        }
        if (request.choferId() == null) {
            throw new BusinessException("El chofer de la ruta es obligatorio");
        }
        if (request.entregas() == null || request.entregas().isEmpty()) {
            throw new BusinessException("La ruta debe tener al menos una entrega");
        }
        request.entregas().forEach(this::validateEntregaRequest);
    }

    private void validateRutaUpdateRequest(RutaUpdateRequest request) {
        if (request == null) throw new BusinessException("El body de la ruta es obligatorio");
        if (request.id() == null) {
            throw new BusinessException("El id de la ruta es obligatorio");
        }
        if (request.descripcion() == null || request.descripcion().isBlank()) {
            throw new BusinessException("La descripcion de la ruta es obligatoria");
        }
        if (request.camionId() == null) {
            throw new BusinessException("El camion de la ruta es obligatorio");
        }
        if (request.choferId() == null) {
            throw new BusinessException("El chofer de la ruta es obligatorio");
        }
        if (request.entregas() == null || request.entregas().isEmpty()) {
            throw new BusinessException("La ruta debe tener al menos una entrega");
        }
        request.entregas().forEach(this::validateEntregaRequest);
    }

    private void validateEntregaRequest(EntregaRequest request) {
        if (request == null) {
            throw new BusinessException("Cada entrega de la ruta es obligatoria");
        }
        if (request.direccion() == null) {
            throw new BusinessException("La direccion de la entrega es obligatoria");
        }
        validateDireccionRequest(request.direccion());
        if (request.entidadBeneficiaria() == null || request.entidadBeneficiaria().id() == null) {
            throw new BusinessException("El id de la entidad beneficiaria es obligatorio");
        }
        if (request.donacion() == null || request.donacion().id() == null) {
            throw new BusinessException("El id de la donacion es obligatorio");
        }
        if (request.pesoKg() <= 0) {
            throw new BusinessException("El peso de la entrega debe ser mayor a cero");
        }
        if (request.volumenM3() <= 0) {
            throw new BusinessException("El volumen de la entrega debe ser mayor a cero");
        }
    }

    private void validateDireccionRequest(DireccionRequest request) {
        if (request.calle() == null || request.calle().isBlank()) {
            throw new BusinessException("La calle es obligatoria");
        }
        if (request.numero() == null || request.numero().isBlank()) {
            throw new BusinessException("El numero es obligatorio");
        }
        if (request.ciudad() == null || request.ciudad().isBlank()) {
            throw new BusinessException("La ciudad es obligatoria");
        }
        if (request.provincia() == null || request.provincia().isBlank()) {
            throw new BusinessException("La provincia es obligatoria");
        }
    }
}
