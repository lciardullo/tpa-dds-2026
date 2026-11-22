package ar.edu.utn.frba.service.entregaService.imp;

import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapter;
import ar.edu.utn.frba.domain.adapter.adapterDonaciones.DonacionesAdapterMapper;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.dtos.commonDto.DireccionRequest;
import ar.edu.utn.frba.dtos.commonDto.DireccionResponse;
import ar.edu.utn.frba.dtos.entrega.DonacionResponse;
import ar.edu.utn.frba.dtos.entrega.EntregaRequest;
import ar.edu.utn.frba.dtos.entrega.EntregaResponse;
import ar.edu.utn.frba.dtos.entrega.EntidadBeneficiariaResponse;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.entrega.Interface.EntregaRepository;
import ar.edu.utn.frba.service.entregaService.Interface.EntregaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EntregaServiceImp implements EntregaService {

    private final EntregaRepository entregaRepository;
    private final DonacionesAdapter donacionesAdapter;
    private final DonacionesAdapterMapper donacionesAdapterMapper;

    public EntregaServiceImp(EntregaRepository entregaRepository,
                             DonacionesAdapter donacionesAdapter,
                             DonacionesAdapterMapper donacionesAdapterMapper) {
        this.entregaRepository = entregaRepository;
        this.donacionesAdapter = donacionesAdapter;
        this.donacionesAdapterMapper = donacionesAdapterMapper;
    }

    @Override
    public List<EntregaResponse> findAll() {
        return entregaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public List<ResumenSegmento> porSegmentos(List<Long> segmentos) {
        return entregaRepository.findPorSegmentos(segmentos.stream().distinct().limit(100).map(String::valueOf).toList())
                .stream().map(e -> new ResumenSegmento(e.getId(), Long.valueOf(e.getIdDonacionSegmentada()),
                        e.getEstado().name(), e.getFechaEntrega(), e.getFotos(), e.isFotosPublicas())).toList();
    }

    @Override
    public EntregaResponse findById(Long id) {
        return toResponse(getEntregaOrThrow(id));
    }

    @Override
    public EntregaResponse create(EntregaRequest request) {
        validateRequest(request);
        Entrega entrega = toEntrega(null, request);
        return toResponse(entregaRepository.save(entrega));
    }

    @Override
    public EntregaResponse update(Long id, EntregaRequest request) {
        validateRequest(request);
        Entrega entrega = getEntregaOrThrow(id);
        if (!request.donacion().id().toString().equals(entrega.getIdDonacion())
                || !request.entidadBeneficiaria().id().toString().equals(entrega.getIdEntidadBeneficiaria()))
            throw new BusinessException("No se puede cambiar la donación o destinataria de una entrega existente");
        entrega.setDireccion(toDireccion(request.direccion()));
        entrega.setPesoKg(request.pesoKg());
        entrega.setVolumenM3(request.volumenM3());
        return toResponse(entregaRepository.save(entrega));
    }

    @Override
    public void deleteById(Long id) {
        Entrega entrega = getEntregaOrThrow(id);
        entregaRepository.delete(entrega);
    }

    private Entrega getEntregaOrThrow(Long id) {
        return entregaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontro entrega con id " + id));
    }

    @Override
    public void actualizarFotos(Long id, List<String> fotos, boolean publicas) {
        if (fotos == null || fotos.isEmpty() || fotos.size() > 4 || fotos.stream().anyMatch(f -> f == null || !f.matches("/imagenes/[0-9a-f-]{36}\\.(jpg|png)")))
            throw new BusinessException("Cargá entre 1 y 4 fotos de recepción mediante el formulario.");
        var entrega = getEntregaOrThrow(id);
        if (entrega.getEstado() != EstadoEntrega.ENTREGADA) throw new BusinessException("Solo se pueden adjuntar fotos a una entrega confirmada.");
        entrega.setFotos(new java.util.ArrayList<>(fotos)); entrega.setFotosPublicas(publicas); entrega.setComprobanteUrl(fotos.getFirst());
        entregaRepository.save(entrega);
    }

    private Entrega toEntrega(Long id, EntregaRequest request) {
        return new Entrega(
                id,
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

    private EntregaResponse toResponse(Entrega entrega) {
        EntidadBeneficiariaResponse entidadBeneficiaria = donacionesAdapterMapper.toEntidadBeneficiariaResponse(
                donacionesAdapter.obtenerEntidadBeneficiaria(parseId(entrega.getIdEntidadBeneficiaria(), "entidad beneficiaria"))
        );
        DonacionResponse donacion = donacionesAdapterMapper.toDonacionResponse(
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

        return new EntregaResponse(
                entrega.getId(),
                new DireccionResponse(
                        entrega.getDireccion().getCalle(),
                        entrega.getDireccion().getNumero(),
                        entrega.getDireccion().getCiudad(),
                        entrega.getDireccion().getProvincia()
                ),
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

    private Long parseId(String rawId, String tipo) {
        try {
            return Long.parseLong(rawId);
        } catch (NumberFormatException e) {
            throw new BusinessException("El id de " + tipo + " no es valido");
        }
    }

    private void validateRequest(EntregaRequest request) {
        if (request == null) throw new BusinessException("El body de la entrega es obligatorio");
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
