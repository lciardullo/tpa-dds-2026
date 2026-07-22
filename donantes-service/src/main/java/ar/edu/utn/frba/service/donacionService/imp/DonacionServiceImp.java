package ar.edu.utn.frba.service.donacionService.imp;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donacion.Segmentador;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.estadoDonaciones.Asignada;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.estadoDonaciones.EnTraslado;
import ar.edu.utn.frba.domain.estadoDonaciones.EntregaFallida;
import ar.edu.utn.frba.domain.estadoDonaciones.ListaParaEntregar;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.donacion.*;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonacionServiceImp implements DonacionService {

    private final DonacionRepository donacionRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;

    public DonacionServiceImp(DonacionRepository donacionRepository, EntidadBeneficiariaRepository entidadBeneficiariaRepository) {
        this.donacionRepository = donacionRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
    }

    @Override
    public List<DonacionResponse> findAll() {
        return donacionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public DonacionResponse findById(Long id) {
        return toResponse(getDonacionOrThrow(id));
    }

    @Override
    public List<DonacionSegmentadaResponse>  create(DonacionCreateRequest request) {
        validateCreateRequest(request);

        Donacion donacion = new Donacion(request.idDonante(), request.descripcion());
        toBienesDonados(request.bienesDonados()).forEach(donacion::agregarBien);
        donacionRepository.save(donacion);
        List<DonacionSegmentada> segmentadas = donacionRepository.saveSegmentadas(
                donacion.getId(),
                Segmentador.segmentarDonacion(donacion)
        );
        return segmentadas.stream().map(this::toDonacionSegmentadaResponse).toList();
    }

    @Override
    public DonacionResponse update(DonacionUpdateRequest request) {
        validateUpdateRequest(request);

        Donacion donacion = getDonacionOrThrow(request.id());
        donacion.setDescripcion(request.descripcion());
        donacion.reemplazarBienes(toBienesDonados(request.bienesDonados()));

        donacionRepository.save(donacion);
        donacionRepository.saveSegmentadas(donacion.getId(), Segmentador.segmentarDonacion(donacion));
        return toResponse(donacion);
    }

    @Override
    public void deleteById(Long id) {
        Donacion donacion = getDonacionOrThrow(id);
        donacionRepository.deleteSegmentadasByDonacionId(id);
        donacionRepository.delete(donacion);
    }

    private Donacion getDonacionOrThrow(Long id) {
        return donacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donacion con id " + id));
    }

    private DonacionSegmentada getDonacionSegmentadaOrThrow(Long id) {
        return donacionRepository.findSegmentadasByDonacionId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donacion con id " + id));
    }

    private DonacionResponse toResponse(Donacion donacion) {
        return new DonacionResponse(
                donacion.getId(),
                donacion.getIdDonante(),
                donacion.getDescripcion(),
                donacion.getBienesDonados().stream().map(this::toBienDonadoResponse).toList()
        );
    }

    private List<BienDonado> toBienesDonados(List<BienDonadoRequest> requests) {
        if (requests == null) {
            return List.of();
        }
        return requests.stream().map(this::toBienDonado).toList();
    }

    private BienDonado toBienDonado(BienDonadoRequest request) {
        return new BienDonado(
                request.descripcion(),
                request.cantidad(),
                request.fotoUrl(),
                request.fechaVencimiento(),
                request.estadoArticulo(),
                request.unidad(),
                toSubCategoria(request.subCategoria())
        );
    }

    private BienDonadoResponse toBienDonadoResponse(BienDonado bienDonado) {
        return new BienDonadoResponse(
                bienDonado.getDescripcion(),
                bienDonado.getCantidad(),
                bienDonado.getFotoUrl(),
                bienDonado.getFechaVencimiento(),
                bienDonado.getEstadoArticulo(),
                bienDonado.getUnidad(),
                toSubCategoriaResponse(bienDonado.getSubCategoria())
        );
    }

    private DonacionSegmentadaResponse toDonacionSegmentadaResponse(DonacionSegmentada donacionSegmentada) {
        return new DonacionSegmentadaResponse(
                donacionSegmentada.getId(),
                donacionSegmentada.getIdDonacion(),
                toBienDonadoResponse(donacionSegmentada.getBienDonado())
        );
    }

    private SubCategoria toSubCategoria(SubCategoriaRequest request) {
        if (request == null) {
            return null;
        }
        return new SubCategoria(request.nombre(), request.requiereEstado(), request.esPerecedero());
    }

    private SubCategoriaResponse toSubCategoriaResponse(SubCategoria subCategoria) {
        if (subCategoria == null) {
            return null;
        }
        return new SubCategoriaResponse(
                subCategoria.getNombre(),
                subCategoria.getRequiereEstado(),
                subCategoria.getEsPerecedero()
        );
    }

    private void validateCreateRequest(DonacionCreateRequest request) {
        if (request == null) throw new BusinessException("El body de la donacion es obligatorio");
        if (request.descripcion() == null || request.descripcion().isBlank()) {
            throw new BusinessException("La descripcion de la donacion es obligatoria");
        }
    }

    private void validateUpdateRequest(DonacionUpdateRequest request) {
        if (request == null) throw new BusinessException("El body de la donacion es obligatorio");
        if (request.descripcion() == null || request.descripcion().isBlank()) {
            throw new BusinessException("La descripcion de la donacion es obligatoria");
        }
    }
    @Override
    public void marcarListaParaEntregar (Long id){
        DonacionSegmentada donacion = donacionRepository.findSegmentadasByDonacionId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación segmentada con ID: " + id));
        donacion.transicionarA(new ListaParaEntregar(),null);
        donacionRepository.saveSegmentadaIndividual(donacion);
    }

    @Override
    public void marcarEnTraslado(Long id){
        DonacionSegmentada donacion = donacionRepository.findSegmentadasByDonacionId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación segmentada con ID: " + id));
        donacion.transicionarA(new EnTraslado(),null);
        donacionRepository.saveSegmentadaIndividual(donacion);

    }

    @Override
    public void marcarEnDeposito(Long id){
        DonacionSegmentada donacion = donacionRepository.findSegmentadasByDonacionId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontrÃ³ la donaciÃ³n segmentada con ID: " + id));
        donacion.transicionarA(new EnDeposito(), "Retorna al deposito");
        donacionRepository.saveSegmentadaIndividual(donacion);
    }

    @Override
    public void marcarEntregaFallida(Long id){
        DonacionSegmentada donacion = donacionRepository.findSegmentadasByDonacionId(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontrÃ³ la donaciÃ³n segmentada con ID: " + id));
        donacion.transicionarA(new EntregaFallida(), "No se pudo entregar");
        donacionRepository.saveSegmentadaIndividual(donacion);
    }

    @Override
    public List<DonacionAsignadaResponse> findSegmentadasAsignadas() {
        return entidadBeneficiariaRepository.findAll().stream()
                .flatMap(entidad -> entidad.getDonacionesAsignadas().stream()
                        .filter(donacion -> donacion.getEstadoActual() instanceof Asignada)
                        .map(donacion -> toDonacionAsignadaResponse(entidad, donacion)))
                .toList();
    }

    private DonacionAsignadaResponse toDonacionAsignadaResponse(EntidadBeneficiaria entidad, DonacionSegmentada donacion) {
        return new DonacionAsignadaResponse(
                donacion.getId(),
                entidad.getId(),
                donacion.getIdDonacion(),
                toBienDonadoResponse(donacion.getBienDonado()),
                toDireccionResponse(entidad)
        );
    }

    private DireccionResponse toDireccionResponse(EntidadBeneficiaria entidad) {
        return new DireccionResponse(
                entidad.getDireccion().getCalle(),
                entidad.getDireccion().getNumero(),
                entidad.getDireccion().getCiudad(),
                entidad.getDireccion().getProvincia()
        );
    }

}
