package ar.edu.utn.frba.service.donacionService.imp;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.dtos.graphql.DonacionSegmentadaGQL;
import ar.edu.utn.frba.dtos.graphql.DonacionSegmentadaGQL.CambioEstadoGQL;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ConsultaDonacionesService {
  private final DonacionRepository donaciones;
  private final DonanteRepository donantes;

  public ConsultaDonacionesService(DonacionRepository donaciones, DonanteRepository donantes) {
    this.donaciones = donaciones;
    this.donantes = donantes;
  }

  public List<DonacionSegmentadaGQL> listar(String estado, String categoria, String subcategoria,
      String desde, String hasta, String donanteId, Integer pagina, Integer tamanio,
      String usuario, boolean esDonante) {
    UUID propietario = resolverDonante(usuario, esDonante, donanteId);
    LocalDate inicio = fecha(desde);
    LocalDate fin = fecha(hasta);
    int numero = pagina == null ? 0 : pagina;
    int limite = tamanio == null ? 50 : tamanio;
    if (numero < 0 || limite < 1 || limite > 100) {
      throw new IllegalArgumentException("pagina debe ser >= 0 y tamanio debe estar entre 1 y 100");
    }
    if (inicio != null && fin != null && inicio.isAfter(fin)) {
      throw new IllegalArgumentException("desde no puede ser posterior a hasta");
    }
    return donaciones.buscarSegmentadas(propietario, texto(estado), texto(categoria), texto(subcategoria),
        inicio == null ? null : inicio.atStartOfDay(),
        fin == null ? null : fin.plusDays(1).atStartOfDay(), numero, limite)
        .stream().map(this::toGraphQL).toList();
  }

  public DonacionSegmentadaGQL obtener(Long id, String usuario, boolean esDonante) {
    UUID propietario = resolverDonante(usuario, esDonante, null);
    return donaciones.findSegmentadaById(id)
        .filter(d -> propietario == null || propietario.equals(d.getIdDonante()))
        .map(this::toGraphQL).orElse(null);
  }

  private UUID resolverDonante(String usuario, boolean esDonante, String parametro) {
    if (esDonante) {
      var coincidencias = donantes.findByEmail(usuario);
      // Nunca usar null como filtro cuando no hay un propietario inequívoco.
      if (coincidencias.size() != 1) {
        throw new AccessDeniedException("La cuenta no tiene un donante asociado de forma univoca");
      }
      return coincidencias.getFirst().getId();
    }
    String id = texto(parametro);
    return id == null ? null : UUID.fromString(id);
  }

  private String texto(String valor) {
    return valor == null || valor.isBlank() ? null : valor.trim();
  }

  private LocalDate fecha(String valor) {
    String normalizado = texto(valor);
    return normalizado == null ? null : LocalDate.parse(normalizado);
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