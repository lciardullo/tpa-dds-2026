package ar.edu.utn.frba.service.donacionService.imp;

import ar.edu.utn.frba.service.eventos.IncentivosEntregaService;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donacion.Segmentador;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.estadoDonaciones.Asignada;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.estadoDonaciones.EnTraslado;
import ar.edu.utn.frba.domain.estadoDonaciones.Entregada;
import ar.edu.utn.frba.domain.estadoDonaciones.EntregaFallida;
import ar.edu.utn.frba.domain.estadoDonaciones.ListaParaEntregar;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.donacion.*;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import ar.edu.utn.frba.mappers.CategoriaDtoMapper;
import ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService;
import ar.edu.utn.frba.domain.entidad.Necesidad;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DonacionServiceImp implements DonacionService {

    private final DonacionRepository donacionRepository;
    private final EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    private final CategoriaService categoriaService;
    private final DonanteRepository donanteRepository;
    private final CoberturaNecesidadesService cobertura;
    private final IncentivosEntregaService incentivos;

    public DonacionServiceImp(DonacionRepository donacionRepository, EntidadBeneficiariaRepository entidadBeneficiariaRepository,
                              CategoriaService categoriaService, DonanteRepository donanteRepository, CoberturaNecesidadesService cobertura,
                              IncentivosEntregaService incentivos) {
        this.donacionRepository = donacionRepository;
        this.entidadBeneficiariaRepository = entidadBeneficiariaRepository;
        this.categoriaService = categoriaService;
        this.donanteRepository = donanteRepository;
        this.cobertura = cobertura;
        this.incentivos = incentivos;
    }

    @Override
    public List<DonacionResponse> findAll() {
        return donacionRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<DonacionSegmentadaVistaResponse> findSegmentadas() {
        return donacionRepository.obtenerDonacionesSegmentadas().stream().map(d ->
                new DonacionSegmentadaVistaResponse(d.getId(), d.getIdDonacion(), d.getIdDonante(),
                        toBienDonadoResponse(d), d.getEstadoActual() == null ? null : d.getEstadoActual().getNombre(),
                        d.getEntidadBeneficiaria() == null ? null : d.getEntidadBeneficiaria().getId())).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Slice<DonacionSegmentadaVistaResponse> paginaPortal(java.util.UUID donanteId,
            Long entidadId, String estado, String categoria, List<String> subcategorias, String buscar,
            int pagina, int tamanio) {
        String texto = buscar.strip().toLowerCase(java.util.Locale.ROOT)
                .replace("!", "!!").replace("%", "!%").replace("_", "!_");
        var paginaSolicitada = org.springframework.data.domain.PageRequest.of(Math.max(0, pagina), Math.clamp(tamanio, 1, 100));
        var resultado = donacionRepository.paginaPortal(donanteId, entidadId, estado, categoria, subcategorias,
                "%" + texto + "%", paginaSolicitada);
        var nombres = new java.util.HashMap<java.util.UUID, String>();
        var ids = resultado.getContent().stream().map(DonacionSegmentada::getIdDonante).distinct().toList();
        for (var persona : donanteRepository.nombresPersonas(ids)) nombres.put(persona.id(), persona.nombre());
        return resultado.map(d -> {
                    var entidad = d.getEntidadBeneficiaria();
                    var donante = d.getDonacion().getDonante();
                    return new DonacionSegmentadaVistaResponse(d.getId(), d.getIdDonacion(), d.getIdDonante(),
                            toBienDonadoResponse(d), d.getEstadoActual() == null ? null : d.getEstadoActual().getNombre(),
                            entidad == null ? null : entidad.getId(), nombres.getOrDefault(donante.getId(), donante.getNombre()),
                            entidad == null ? null : entidad.getRazonSocial());
                });
    }

    @Override
    public DonacionSegmentadaResponse findSegmentadaById(Long id) {
        return toDonacionSegmentadaResponse(getDonacionSegmentadaOrThrow(id));
    }

    @Override
    public DonacionResponse findById(Long id) {
        return toResponse(getDonacionOrThrow(id));
    }

    @Override
    public List<DonacionSegmentadaResponse>  create(DonacionCreateRequest request) {
        validateCreateRequest(request);

        Donacion donacion = new Donacion(donanteRepository.findById(request.idDonante())
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donante con id " + request.idDonante())),
                request.descripcion());
        toBienesDonados(request.bienesDonados()).forEach(donacion::agregarBien);
        Donacion donacionGuardada = donacionRepository.save(donacion);
        List<DonacionSegmentada> segmentadas = donacionRepository.saveSegmentadas(
                donacionGuardada,
                Segmentador.segmentarDonacion(donacionGuardada)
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
        donacionRepository.saveSegmentadas(donacion, Segmentador.segmentarDonacion(donacion));
        return toResponse(donacion);
    }

    @Override
    public void deleteById(Long id) {
        Donacion donacion = getDonacionOrThrow(id);
        donacionRepository.delete(donacion);
    }

    private Donacion getDonacionOrThrow(Long id) {
        return donacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donacion con id " + id));
    }

    private DonacionSegmentada getDonacionSegmentadaOrThrow(Long id) {
        return donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro donacion con id " + id));
    }

    private DonacionResponse toResponse(Donacion donacion) {
        return new DonacionResponse(
                donacion.getId(),
                donacion.getIdDonante(),
                donacion.getDonante().getTipoDonante(),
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
        validarMedidasLogistica(request);
        if (request.fechaVencimiento() != null && request.fechaVencimiento().isBefore(Necesidad.hoy()))
            throw new BusinessException("El bien '" + request.descripcion() + "' tiene una fecha de vencimiento pasada");
        return new BienDonado(
                request.descripcion(),
                request.cantidad(),
                request.fotoUrl(),
                request.fechaVencimiento(),
                request.estadoArticulo(),
                request.unidad(),
                categoriaService.getSubCategoria(request.subCategoriaId()),
                request.pesoKg(),
                request.volumenM3()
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
                toSubCategoriaResponse(bienDonado.getSubCategoria()),
                bienDonado.getPesoKg(),
                bienDonado.getVolumenM3()
        );
    }

    private DonacionSegmentadaResponse toDonacionSegmentadaResponse(DonacionSegmentada donacionSegmentada) {
        return new DonacionSegmentadaResponse(
                donacionSegmentada.getId(),
                donacionSegmentada.getIdDonacion(),
                toBienDonadoResponse(donacionSegmentada)
        );
    }

    private BienDonadoResponse toBienDonadoResponse(DonacionSegmentada donacionSegmentada) {
        BienDonado representativo = donacionSegmentada.getBienRepresentativo();
        return new BienDonadoResponse(
                representativo.getDescripcion(),
                donacionSegmentada.getCantidadTotal(),
                representativo.getFotoUrl(),
                representativo.getFechaVencimiento(),
                representativo.getEstadoArticulo(),
                representativo.getUnidad(),
                toSubCategoriaResponse(representativo.getSubCategoria()),
                donacionSegmentada.getPesoKgTotal(),
                donacionSegmentada.getVolumenM3Total()
        );
    }

    private SubCategoriaResponse toSubCategoriaResponse(ar.edu.utn.frba.domain.categoria.SubCategoria subCategoria) {
        if (subCategoria == null) {
            return null;
        }
        return CategoriaDtoMapper.toResponse(subCategoria);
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

    private void validarMedidasLogistica(BienDonadoRequest request) {
        if (request == null) {
            throw new BusinessException("El bien donado es obligatorio");
        }
        if (request.pesoKg() == null || request.pesoKg().signum() <= 0) {
            throw new BusinessException("El pesoKg del bien donado debe ser mayor a cero");
        }
        if (request.volumenM3() == null || request.volumenM3().signum() <= 0) {
            throw new BusinessException("El volumenM3 del bien donado debe ser mayor a cero");
        }
    }
    @Override
    public void marcarListaParaEntregar (Long id){
        DonacionSegmentada donacion = donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación segmentada con ID: " + id));
        donacion.transicionarA(new ListaParaEntregar(),null);
        donacionRepository.saveSegmentadaIndividual(donacion);
    }

    @Override
    public void marcarVencida(Long id) {
        DonacionSegmentada segmento = donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación segmentada con ID: " + id));
        segmento.marcarComoVencida();
        donacionRepository.saveSegmentadaIndividual(segmento);
    }

    @Override
    public void actualizarFoto(Long id, String fotoUrl) {
        if (fotoUrl == null || !fotoUrl.matches("/imagenes/[0-9a-f-]{36}\\.(jpg|png)"))
            throw new IllegalArgumentException("Cargá una foto JPEG o PNG desde el formulario.");
        var segmento = donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación segmentada con ID: " + id));
        segmento.getBienRepresentativo().actualizarFoto(fotoUrl);
    }

    @Override
    public void marcarEnTraslado(Long id){
        DonacionSegmentada donacion = donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación segmentada con ID: " + id));
        donacion.transicionarA(new EnTraslado(),null);
        donacionRepository.saveSegmentadaIndividual(donacion);

    }

    @Override
    public void marcarEntregada(Long id) {
        DonacionSegmentada donacion = donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación segmentada con ID: " + id));
        donacion.transicionarA(new Entregada(), null);
        cobertura.actualizarRecepcion(donacion, "Entregada", Necesidad.hoy());
        incentivos.registrar(donacion, java.time.LocalDateTime.now(Necesidad.ZONA));
        donacionRepository.saveSegmentadaIndividual(donacion);
    }

    @Override
    public void marcarEnDeposito(Long id){
        DonacionSegmentada donacion = donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontrÃ³ la donaciÃ³n segmentada con ID: " + id));
        donacion.transicionarA(new EnDeposito(), "Retorna al deposito");
        cobertura.actualizarRecepcion(donacion, "En Depósito", Necesidad.hoy());
        donacion.liberarAsignacionEnDeposito();
        donacionRepository.saveSegmentadaIndividual(donacion);
    }

    @Override
    public void replanificar(Long id) {
        DonacionSegmentada donacion = donacionRepository.findSegmentadaParaActualizar(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la donación segmentada con ID: " + id));
        donacion.transicionarA(new Asignada(), "Se conserva la entidad asignada para replanificar la entrega");
        donacionRepository.saveSegmentadaIndividual(donacion);
    }

    @Override
    public void marcarEntregaFallida(Long id){
        DonacionSegmentada donacion = donacionRepository.findSegmentadaParaActualizar(id)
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
                toBienDonadoResponse(donacion),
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
