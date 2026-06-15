package ar.edu.utn.frba.service.rutaService.imp;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.domain.resultadoPlanificacion.RutaPlanificada;
import ar.edu.utn.frba.dtos.camion.CamionCreateRequest;
import ar.edu.utn.frba.dtos.camion.CamionResponse;
import ar.edu.utn.frba.dtos.camion.CamionUpdateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferCreateRequest;
import ar.edu.utn.frba.dtos.chofer.ChoferResponse;
import ar.edu.utn.frba.dtos.chofer.ChoferUpdateRequest;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.entrega.DonacionResponse;
import ar.edu.utn.frba.dtos.entrega.EntregaRequest;
import ar.edu.utn.frba.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dtos.entrega.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.dtos.ruta.RutaCreateRequest;
import ar.edu.utn.frba.dtos.ruta.RutaResponse;
import ar.edu.utn.frba.dtos.ruta.RutaUpdateRequest;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.ruta.Interface.RutaRepository;
import ar.edu.utn.frba.service.rutaService.Interface.RutaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RutaServiceImp implements RutaService {

    private final RutaRepository rutaRepository;

    public RutaServiceImp(RutaRepository rutaRepository) {
        this.rutaRepository = rutaRepository;
    }

    @Override
    public List<CamionResponse> findAllCamiones() {
        return rutaRepository.findAllCamiones().stream().map(this::toCamionResponse).toList();
    }

    @Override
    public CamionResponse findCamionById(Long id) {
        return toCamionResponse(getCamionOrThrow(id));
    }

    @Override
    public CamionResponse createCamion(CamionCreateRequest request) {
        validateCamionCreateRequest(request);
        Camion camion = new Camion(
                request.patente(),
                request.capacidadVolumenM3(),
                request.alturaM(),
                request.capacidadCargaKg()
        );
        return toCamionResponse(rutaRepository.saveCamion(camion));
    }

    @Override
    public CamionResponse updateCamion(CamionUpdateRequest request) {
        validateCamionUpdateRequest(request);
        Camion camion = getCamionOrThrow(request.id());
        camion.setPatente(request.patente());
        camion.setCapacidadVolumenM3(request.capacidadVolumenM3());
        camion.setAlturaM(request.alturaM());
        camion.setCapacidadCargaKg(request.capacidadCargaKg());
        return toCamionResponse(rutaRepository.saveCamion(camion));
    }

    @Override
    public CamionResponse darDeBajaCamion(Long id) {
        Camion camion = getCamionOrThrow(id);
        if (rutaRepository.existsRutaActivaByCamionId(id)) {
            throw new BusinessException("No se puede dar de baja un camion con una ruta en curso");
        }
        camion.darDeBaja();
        return toCamionResponse(rutaRepository.saveCamion(camion));
    }

    @Override
    public void deleteCamionById(Long id) {
        Camion camion = getCamionOrThrow(id);
        if (rutaRepository.existsRutaByCamionId(id)) {
            throw new BusinessException("No se puede eliminar un camion asignado a una ruta");
        }
        rutaRepository.deleteCamion(camion);
    }

    @Override
    public List<ChoferResponse> findAllChoferes() {
        return rutaRepository.findAllChoferes().stream().map(this::toChoferResponse).toList();
    }

    @Override
    public ChoferResponse findChoferById(Long id) {
        return toChoferResponse(getChoferOrThrow(id));
    }

    @Override
    public ChoferResponse createChofer(ChoferCreateRequest request) {
        validateChoferCreateRequest(request);
        Chofer chofer = new Chofer(
                request.nombre(),
                request.apellido(),
                request.dni(),
                request.telefono()
        );
        return toChoferResponse(rutaRepository.saveChofer(chofer));
    }

    @Override
    public ChoferResponse updateChofer(ChoferUpdateRequest request) {
        validateChoferUpdateRequest(request);
        Chofer chofer = getChoferOrThrow(request.id());
        chofer.setNombre(request.nombre());
        chofer.setApellido(request.apellido());
        chofer.setDni(request.dni());
        chofer.setTelefono(request.telefono());
        return toChoferResponse(rutaRepository.saveChofer(chofer));
    }

    @Override
    public ChoferResponse darDeBajaChofer(Long id) {
        Chofer chofer = getChoferOrThrow(id);
        if (rutaRepository.existsRutaActivaByChoferId(id)) {
            throw new BusinessException("No se puede dar de baja un chofer con una ruta en curso");
        }
        chofer.darDeBaja();
        return toChoferResponse(rutaRepository.saveChofer(chofer));
    }

    @Override
    public void deleteChoferById(Long id) {
        Chofer chofer = getChoferOrThrow(id);
        if (rutaRepository.existsRutaByChoferId(id)) {
            throw new BusinessException("No se puede eliminar un chofer asignado a una ruta");
        }
        rutaRepository.deleteChofer(chofer);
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
        RutaPlanificada rutaPlanificada = new RutaPlanificada(
                request.descripcion(),
                camion.getId(),
                chofer.getId(),
                toEntregas(request.entregas())
        );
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
        rutaPlanificada.setCamionId(camion.getId());
        rutaPlanificada.setChoferId(chofer.getId());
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
    public RutaResponse iniciarRuta(Long id) {
        RutaPlanificada rutaPlanificada = getRutaOrThrow(id);
        if (!rutaPlanificada.getEstado().equals(EstadoRuta.PENDIENTE)) {
            throw new BusinessException("Solo se puede iniciar una ruta pendiente");
        }
        getCamionActivoOrThrow(rutaPlanificada.getCamionId());
        getChoferActivoOrThrow(rutaPlanificada.getChoferId());
        rutaPlanificada.iniciar();
        return toRutaResponse(rutaRepository.saveRuta(rutaPlanificada));
    }

    @Override
    public RutaResponse finalizarRuta(Long id) {
        RutaPlanificada rutaPlanificada = getRutaOrThrow(id);
        if (!rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO)) {
            throw new BusinessException("Solo se puede finalizar una ruta en curso");
        }
        rutaPlanificada.finalizar();
        return toRutaResponse(rutaRepository.saveRuta(rutaPlanificada));
    }

    private Camion getCamionOrThrow(Long id) {
        return rutaRepository.findCamionById(id)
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
                        && rutaPlanificada.getCamionId().equals(camionId)
                        && rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO));
        if (ocupado) {
            throw new BusinessException("El camion seleccionado ya tiene una ruta en curso");
        }
        return camion;
    }

    private Chofer getChoferOrThrow(Long id) {
        return rutaRepository.findChoferById(id)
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
                        && rutaPlanificada.getChoferId().equals(choferId)
                        && rutaPlanificada.getEstado().equals(EstadoRuta.EN_CURSO));
        if (ocupado) {
            throw new BusinessException("El chofer seleccionado ya tiene una ruta en curso");
        }
        return chofer;
    }

    private RutaPlanificada getRutaOrThrow(Long id) {
        return rutaRepository.findRutaById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro ruta con id " + id));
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
                toDireccion(request.direccion()),
                new EntidadBeneficiaria(
                        request.entidadBeneficiaria().razonSocial(),
                        toDireccion(request.entidadBeneficiaria().direccion())
                ),
                new Donacion(request.donacion().id(), request.donacion().descripcion())
        );
    }

    private Direccion toDireccion(DireccionRequest request) {
        return new Direccion(
                request.calle(),
                request.numero(),
                request.ciudad(),
                request.provincia()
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

    private RutaResponse toRutaResponse(RutaPlanificada rutaPlanificada) {
        return new RutaResponse(
                rutaPlanificada.getId(),
                rutaPlanificada.getDescripcion(),
                toCamionResponse(getCamionOrThrow(rutaPlanificada.getCamionId())),
                toChoferResponse(getChoferOrThrow(rutaPlanificada.getChoferId())),
                rutaPlanificada.getEntregas().stream().map(this::toEntregaResponse).toList(),
                rutaPlanificada.getEstado(),
                rutaPlanificada.getFechaInicio(),
                rutaPlanificada.getFechaFin()
        );
    }

    private EntregaResponse toEntregaResponse(Entrega entrega) {
        return new EntregaResponse(
                entrega.getId(),
                toDireccionResponse(entrega.getDireccion()),
                new EntidadBeneficiariaResponse(
                        entrega.getEntidadBeneficiaria().getRazonSocial(),
                        toDireccionResponse(entrega.getEntidadBeneficiaria().getDireccion())
                ),
                new DonacionResponse(
                        entrega.getDonacion().getId(),
                        entrega.getDonacion().getDescripcion()
                )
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

    private void validateCamionCreateRequest(CamionCreateRequest request) {
        if (request == null) throw new BusinessException("El body del camion es obligatorio");
        if (request.patente() == null || request.patente().isBlank()) {
            throw new BusinessException("La patente del camion es obligatoria");
        }
        if (request.capacidadVolumenM3() <= 0) {
            throw new BusinessException("La capacidad de volumen del camion debe ser mayor a cero");
        }
        if (request.alturaM() <= 0) {
            throw new BusinessException("La altura del camion debe ser mayor a cero");
        }
        if (request.capacidadCargaKg() <= 0) {
            throw new BusinessException("La capacidad de carga del camion debe ser mayor a cero");
        }
    }

    private void validateCamionUpdateRequest(CamionUpdateRequest request) {
        if (request == null) throw new BusinessException("El body del camion es obligatorio");
        if (request.id() == null) {
            throw new BusinessException("El id del camion es obligatorio");
        }
        if (request.patente() == null || request.patente().isBlank()) {
            throw new BusinessException("La patente del camion es obligatoria");
        }
        if (request.capacidadVolumenM3() <= 0) {
            throw new BusinessException("La capacidad de volumen del camion debe ser mayor a cero");
        }
        if (request.alturaM() <= 0) {
            throw new BusinessException("La altura del camion debe ser mayor a cero");
        }
        if (request.capacidadCargaKg() <= 0) {
            throw new BusinessException("La capacidad de carga del camion debe ser mayor a cero");
        }
    }

    private void validateChoferCreateRequest(ChoferCreateRequest request) {
        if (request == null) throw new BusinessException("El body del chofer es obligatorio");
        if (request.nombre() == null || request.nombre().isBlank()) {
            throw new BusinessException("El nombre del chofer es obligatorio");
        }
        if (request.apellido() == null || request.apellido().isBlank()) {
            throw new BusinessException("El apellido del chofer es obligatorio");
        }
        if (request.dni() == null || request.dni().isBlank()) {
            throw new BusinessException("El dni del chofer es obligatorio");
        }
        if (request.telefono() == null || request.telefono().isBlank()) {
            throw new BusinessException("El telefono del chofer es obligatorio");
        }
    }

    private void validateChoferUpdateRequest(ChoferUpdateRequest request) {
        if (request == null) throw new BusinessException("El body del chofer es obligatorio");
        if (request.id() == null) {
            throw new BusinessException("El id del chofer es obligatorio");
        }
        if (request.nombre() == null || request.nombre().isBlank()) {
            throw new BusinessException("El nombre del chofer es obligatorio");
        }
        if (request.apellido() == null || request.apellido().isBlank()) {
            throw new BusinessException("El apellido del chofer es obligatorio");
        }
        if (request.dni() == null || request.dni().isBlank()) {
            throw new BusinessException("El dni del chofer es obligatorio");
        }
        if (request.telefono() == null || request.telefono().isBlank()) {
            throw new BusinessException("El telefono del chofer es obligatorio");
        }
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
        if (request.entidadBeneficiaria() == null) {
            throw new BusinessException("La entidad beneficiaria de la entrega es obligatoria");
        }
        if (request.entidadBeneficiaria().razonSocial() == null || request.entidadBeneficiaria().razonSocial().isBlank()) {
            throw new BusinessException("La razon social de la entidad beneficiaria es obligatoria");
        }
        if (request.entidadBeneficiaria().direccion() == null) {
            throw new BusinessException("La direccion de la entidad beneficiaria es obligatoria");
        }
        validateDireccionRequest(request.entidadBeneficiaria().direccion());
        if (request.donacion() == null) {
            throw new BusinessException("La donacion de la entrega es obligatoria");
        }
        if (request.donacion().id() == null) {
            throw new BusinessException("El id de la donacion es obligatorio");
        }
        if (request.donacion().descripcion() == null || request.donacion().descripcion().isBlank()) {
            throw new BusinessException("La descripcion de la donacion es obligatoria");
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
