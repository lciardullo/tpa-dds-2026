package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter;
import ar.edu.utn.frba.event.DonacionAsignadaPublisher;
import ar.edu.utn.frba.event.dto.DonanteDonacionAsignadaEvent;
import ar.edu.utn.frba.event.dto.EntidadDonacionAsignadaEvent;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.estadoDonaciones.Asignada;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.dtos.commonDto.MedioContactoResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaCreateRequest;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.entidadBeneficiaria.EntidadBeneficiariaUpdateRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.mappers.CommonDtoMapper;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.entidadService.Interface.EntidadBeneficiariaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;
import java.util.UUID;

import static ar.edu.utn.frba.mappers.CommonDtoMapper.*;

@Service
@Transactional
public class EntidadBeneficiariaServiceImp implements EntidadBeneficiariaService {

    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;
    private final DonacionAsignadaPublisher donacionAsignadaPublisher;
    private final IncentivosAdapter incentivosAdapter;
    private final CoberturaNecesidadesService cobertura;

    public EntidadBeneficiariaServiceImp(EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                                         DonacionRepository donacionRepository,
                                         DonanteRepository donanteRepository,
                                         DonacionAsignadaPublisher donacionAsignadaPublisher,
                                         IncentivosAdapter incentivosAdapter, CoberturaNecesidadesService cobertura) {
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.donacionRepository = donacionRepository;
        this.donanteRepository = donanteRepository;
        this.donacionAsignadaPublisher = donacionAsignadaPublisher;
        this.incentivosAdapter = incentivosAdapter;
        this.cobertura = cobertura;
    }

    @Override
    public EntidadBeneficiariaResponse crearEntidad(EntidadBeneficiariaCreateRequest request) {
        EntidadBeneficiaria entidadBeneficiaria = new EntidadBeneficiaria(
                request.razonSocial(),
                toDireccion(request.direccion()),
                toTelefono(request.telefono())
        );

        if (request.mails() != null) {
            request.mails().stream()
                    .map(CommonDtoMapper::toEmail)
                    .forEach(entidadBeneficiaria::agregarEmails);
        }

        this.save(entidadBeneficiaria);
        return toResponse(entidadBeneficiaria);
    }

    @Override
    public List<EntidadBeneficiariaResponse> findAll() {
        return entidadBeneficiariaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public EntidadBeneficiariaResponse findById(Long id) {
        return toResponse(getEntidadOrThrow(id));
    }

    @Override
    public MedioContactoResponse findMediosContactoById(Long id) {
        EntidadBeneficiaria entidadBeneficiaria = getEntidadOrThrow(id);
        return toMedioContactoResponse(getMedioContactoNotificacion(entidadBeneficiaria));
    }

    @Override
    public EntidadBeneficiariaResponse update(EntidadBeneficiariaUpdateRequest request) {
        validateUpdateRequest(request);
        EntidadBeneficiaria entidadBeneficiaria = getEntidadOrThrow(request.id());

        if (request.razonSocial() != null && !request.razonSocial().isBlank()) {
            entidadBeneficiaria.setRazonSocial(request.razonSocial());
        }
        if (request.direccion() != null) {
            entidadBeneficiaria.setDireccion(toDireccion(request.direccion()));
        }
        if (request.telefono() != null) {
            entidadBeneficiaria.setTelefono(toTelefono(request.telefono()));
        }
        if (request.mails() != null) {
            entidadBeneficiaria.reemplazarEmails(request.mails().stream()
                    .map(CommonDtoMapper::toEmail)
                    .toArray(MedioContacto[]::new));
        }

        this.save(entidadBeneficiaria);
        return toResponse(entidadBeneficiaria);
    }

    @Override
    public EntidadBeneficiariaResponse save(EntidadBeneficiaria entidadBeneficiaria){
        return toResponse(entidadBeneficiariaRepository.save(entidadBeneficiaria));
    }

    @Override
    public void deleteById(Long id) {
        EntidadBeneficiaria entidadBeneficiaria = getEntidadOrThrow(id);
        entidadBeneficiariaRepository.delete(entidadBeneficiaria);
    }

    @Override
    public EntidadBeneficiariaResponse asignarDonacion(Long entidadBeneficiariaId, Long donacionSegmentadaId) {
        return asignarDonacion(entidadBeneficiariaId, donacionSegmentadaId, null);
    }

    @Override
    public EntidadBeneficiariaResponse asignarDonacion(Long entidadBeneficiariaId, Long donacionSegmentadaId, Long necesidadId) {
        EntidadBeneficiaria entidadBeneficiaria = getEntidadOrThrow(entidadBeneficiariaId);
        DonacionSegmentada donacionSegmentada = getDonacionSegmentadaOrThrow(donacionSegmentadaId);
        Donante donante = getDonanteOrThrow(donacionSegmentada.getIdDonante());

        validarAsignacionFinal(entidadBeneficiaria, donacionSegmentada);

        if (necesidadId == null) {
            var compatibles = entidadBeneficiaria.getNecesidades().stream()
                    .filter(n -> !n.estaSatisfecha() && java.util.Objects.equals(n.getSubCategoria().getId(), donacionSegmentada.getSubCategoria().getId()))
                    .toList();
            if (compatibles.size() != 1) throw new BusinessException("Elegí la necesidad que cubrirá la donación");
            necesidadId = compatibles.getFirst().getId();
        }
        donacionSegmentada.setNecesidad(cobertura.seleccionar(necesidadId, entidadBeneficiariaId, donacionSegmentada.getSubCategoria().getId()));
        donacionSegmentada.transicionarA(new Asignada(),null);
        donacionSegmentada.setFechaAsignacion(new Date());
        entidadBeneficiaria.agregarDonacionAsignada(donacionSegmentada);
        donacionRepository.saveSegmentadaIndividual(donacionSegmentada);
        donacionAsignadaPublisher.publicarAsignacionAEntidad(toNotificationRequest(entidadBeneficiaria));
        donacionAsignadaPublisher.publicarAvisoADonante(toNotificationDonanteRequest(donante));
        procesarDonacionEnIncentivos(donacionSegmentada, entidadBeneficiaria);
        entidadBeneficiariaRepository.save(entidadBeneficiaria);
        return toResponse(entidadBeneficiaria);
    }

    @Override
    public EntidadBeneficiaria getEntidadOrThrow(Long id) {
        return entidadBeneficiariaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro entidad beneficiaria con id " + id));
    }

    private DonacionSegmentada getDonacionSegmentadaOrThrow(Long id) {
        return donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donacion segmentada con id " + id));
    }

    private Donante getDonanteOrThrow(UUID id) {
        return donanteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro el donante con id " + id));
    }

    private void validarAsignacionFinal(EntidadBeneficiaria entidadBeneficiaria, DonacionSegmentada donacionSegmentada) {
        donacionSegmentada.validarNoVencida();
        if (donacionSegmentada.getEstadoActual() == null || !(donacionSegmentada.getEstadoActual() instanceof EnDeposito)) {
            throw new BusinessException("La donacion segmentada con id " + donacionSegmentada.getId()
                    + " no esta en deposito");
        }

        if (!donacionSegmentada.isRankingGenerado()) {
            throw new BusinessException("La donacion segmentada con id " + donacionSegmentada.getId()
                    + " no tiene ranking generado");
        }

        boolean entidadFormaParteDelRanking = donacionSegmentada.getListaCandidatos().stream()
                .anyMatch(candidata -> candidata.getEntidad().getId().equals(entidadBeneficiaria.getId()));

        if (!entidadFormaParteDelRanking) {
            throw new BusinessException("La entidad beneficiaria con id " + entidadBeneficiaria.getId()
                    + " no pertenece al ranking de la donacion segmentada " + donacionSegmentada.getId());
        }

        boolean yaFueAsignada = entidadBeneficiaria.getDonacionesAsignadas().stream()
                .anyMatch(donacion -> donacion.getId().equals(donacionSegmentada.getId()));

        if (yaFueAsignada || donacionSegmentada.getFechaAsignacion() != null || donacionSegmentada.getEstadoActual() instanceof Asignada) {
            throw new BusinessException("La donacion segmentada con id " + donacionSegmentada.getId()
                    + " ya fue asignada");
        }
    }

    private EntidadDonacionAsignadaEvent toNotificationRequest(EntidadBeneficiaria entidadBeneficiaria) {
        MedioContacto medioContacto = getMedioContactoNotificacion(entidadBeneficiaria);

        return new EntidadDonacionAsignadaEvent(
                entidadBeneficiaria.getId().toString(),
                entidadBeneficiaria.getRazonSocial(),
                medioContacto,
                "ENTIDAD_DONACION_ASIGNADA",
                null
        );
    }

    private DonanteDonacionAsignadaEvent toNotificationDonanteRequest(Donante donante) {
        MedioContacto medioContacto = getMedioContactoNotificacion(donante);

        return new DonanteDonacionAsignadaEvent(
                donante.getId().toString(),
                donante.getNombre(),
                medioContacto,
                "DONANTE_DONACION_ASIGNADA",
                null
        );
    }

    private MedioContacto getMedioContactoNotificacion(EntidadBeneficiaria entidadBeneficiaria) {
        if (!entidadBeneficiaria.getMails().isEmpty()) {
            return entidadBeneficiaria.getMails().getFirst();
        }

        if (entidadBeneficiaria.getTelefono() != null) {
            return entidadBeneficiaria.getTelefono();
        }

        throw new BusinessException("La entidad beneficiaria no tiene un medio de contacto para notificaciones");
    }

    private MedioContacto getMedioContactoNotificacion(Donante donante) {
        if (donante.getMedioPreferido() != null) {
            return donante.getMedioPreferido();
        }

        throw new BusinessException("El donante no tiene un medio de contacto para notificaciones");
    }

    private EntidadBeneficiariaResponse toResponse(EntidadBeneficiaria entidadBeneficiaria) {
        return new EntidadBeneficiariaResponse(
                entidadBeneficiaria.getId(),
                entidadBeneficiaria.getRazonSocial(),
                toTelefonoResponse(entidadBeneficiaria.getTelefono()),
                entidadBeneficiaria.getMails().stream().map(CommonDtoMapper::toEmailResponse).toList(),
                toDireccionResponse(entidadBeneficiaria.getDireccion())
        );
    }

    private void validateUpdateRequest(EntidadBeneficiariaUpdateRequest request) {
        if (request == null) throw new BusinessException("El body de la entidad beneficiaria es obligatorio");
    }

    private void procesarDonacionEnIncentivos(
            DonacionSegmentada donacionSegmentada,
            EntidadBeneficiaria entidadBeneficiaria
    ) {
        BigDecimal valorEstimado = donacionSegmentada.getCantidadTotal();

        incentivosAdapter.procesarDonacion(
                donacionSegmentada.getIdDonacion(),
                donacionSegmentada.getIdDonante(),
                entidadBeneficiaria.getId(),
                donacionSegmentada.getSubCategoria() != null
                        ? donacionSegmentada.getSubCategoria().getCategoria().getNombre()
                        : null,
                1,
                valorEstimado,
                "REGISTRADA",
                LocalDateTime.now()
        );
    }
}
