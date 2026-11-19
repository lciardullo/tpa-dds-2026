package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.historialDeEstado.HistorialDeEstado;
import ar.edu.utn.frba.dtos.graphql.DonacionSegmentadaGQL;
import ar.edu.utn.frba.dtos.graphql.DonacionSegmentadaGQL.CambioEstadoGQL;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
@Transactional(readOnly = true)
public class DonacionGraphQLController {

  private final DonacionRepository donacionRepository;

  public DonacionGraphQLController(DonacionRepository donacionRepository) {
    this.donacionRepository = donacionRepository;
  }

  @QueryMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE')")
  public List<DonacionSegmentadaGQL> donaciones(
      @Argument String estado,
      @Argument String categoria,
      @Argument String subcategoria,
      @Argument String desde,
      @Argument String hasta,
      @Argument String donanteId,
      Authentication auth
  ) {
    UUID filtroDonante = resolverFiltroDonante(auth, donanteId);
    LocalDate fechaDesde = (desde != null && !desde.isBlank()) ? LocalDate.parse(desde.trim()) : null;
    LocalDate fechaHasta = (hasta != null && !hasta.isBlank()) ? LocalDate.parse(hasta.trim()) : null;

    return donacionRepository.obtenerDonacionesSegmentadas().stream()
        .filter(d -> filtroDonante == null || filtroDonante.equals(d.getIdDonante()))
        .filter(d -> coincideTexto(estado, d.getEstadoActual() == null ? null : d.getEstadoActual().getNombre()))
        .filter(d -> coincideTexto(categoria, d.getSubCategoria().getCategoria().getNombre()))
        .filter(d -> coincideTexto(subcategoria, d.getSubCategoria().getNombre()))
        .filter(d -> cumpleRangoFechas(d, fechaDesde, fechaHasta))
        .map(this::toGraphQL)
        .toList();
  }

  @QueryMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE')")
  public DonacionSegmentadaGQL donacion(@Argument Long id, Authentication auth) {
    UUID filtroDonante = resolverFiltroDonante(auth, null);

    return donacionRepository.findSegmentadaById(id)
        .filter(d -> filtroDonante == null || filtroDonante.equals(d.getIdDonante()))
        .map(this::toGraphQL)
        .orElse(null);
  }

  private UUID resolverFiltroDonante(Authentication auth, String donanteIdParam) {
    boolean esDonante = auth.getAuthorities().stream()
        .anyMatch(a -> "ROLE_DONANTE".equals(a.getAuthority()));

    if (esDonante) {
      // Para DONANTE se fuerza su propio UUID (subject del JWT) y se ignora cualquier parámetro externo.
      return UUID.fromString(auth.getName());
    }

    if (donanteIdParam != null && !donanteIdParam.isBlank()) {
      return UUID.fromString(donanteIdParam.trim());
    }
    return null;
  }

  private boolean coincideTexto(String filtro, String valorActual) {
    if (filtro == null || filtro.isBlank()) {
      return true;
    }
    return valorActual != null && valorActual.equalsIgnoreCase(filtro.trim());
  }

  private boolean cumpleRangoFechas(DonacionSegmentada d, LocalDate desde, LocalDate hasta) {
    if (desde == null && hasta == null) {
      return true;
    }
    List<HistorialDeEstado> historial = d.getHistorialDeEstados();
    if (historial == null || historial.isEmpty() || historial.getFirst().getFechaHora() == null) {
      return false;
    }
    LocalDate fechaCreacion = historial.getFirst().getFechaHora().toLocalDate();
    if (desde != null && fechaCreacion.isBefore(desde)) {
      return false;
    }
    if (hasta != null && fechaCreacion.isAfter(hasta)) {
      return false;
    }
    return true;
  }

  private DonacionSegmentadaGQL toGraphQL(DonacionSegmentada d) {
    BienDonado rep = d.getBienRepresentativo();

    List<CambioEstadoGQL> historial = d.getHistorialDeEstados().stream()
        .map(h -> new CambioEstadoGQL(
            h.getEstadoDonacion() != null ? h.getEstadoDonacion().getNombre() : "",
            h.getFechaHora() != null ? h.getFechaHora().toString() : "",
            h.getJustificacion()
        ))
        .toList();

    return new DonacionSegmentadaGQL(
        d.getId(),
        d.getIdDonacion(),
        rep.getDescripcion(),
        d.getIdDonante().toString(),
        d.getDonacion().getDonante().getNombre(),
        d.getSubCategoria().getCategoria().getNombre(),
        d.getSubCategoria().getNombre(),
        d.getCantidadTotal() != null ? d.getCantidadTotal().doubleValue() : 0.0,
        rep.getUnidad().name(),
        d.getPesoKgTotal() != null ? d.getPesoKgTotal().doubleValue() : null,
        d.getVolumenM3Total() != null ? d.getVolumenM3Total().doubleValue() : null,
        rep.getFechaVencimiento() != null ? rep.getFechaVencimiento().toString() : null,
        rep.getEstadoArticulo() != null ? rep.getEstadoArticulo().name() : null,
        d.getEntidadBeneficiaria() != null ? d.getEntidadBeneficiaria().getRazonSocial() : null,
        d.getEstadoActual() != null ? d.getEstadoActual().getNombre() : null,
        historial
    );
  }
}