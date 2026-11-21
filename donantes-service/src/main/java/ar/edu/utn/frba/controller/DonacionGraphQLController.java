package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.graphql.DonacionSegmentadaGQL;
import ar.edu.utn.frba.service.donacionService.imp.ConsultaDonacionesService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
public class DonacionGraphQLController {
  private final ConsultaDonacionesService consultas;

  public DonacionGraphQLController(ConsultaDonacionesService consultas) {
    this.consultas = consultas;
  }

  @QueryMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE')")
  public List<DonacionSegmentadaGQL> donaciones(
      @Argument String estado, @Argument String categoria, @Argument String subcategoria,
      @Argument String desde, @Argument String hasta, @Argument String donanteId,
      @Argument Integer pagina, @Argument Integer tamanio, Authentication auth) {
    return consultas.listar(estado, categoria, subcategoria, desde, hasta, donanteId,
        pagina, tamanio, auth.getName(), esDonante(auth));
  }

  @QueryMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE', 'DONANTE')")
  public DonacionSegmentadaGQL donacion(@Argument Long id, Authentication auth) {
    return consultas.obtener(id, auth.getName(), esDonante(auth));
  }

  private boolean esDonante(Authentication auth) {
    return auth.getAuthorities().stream().anyMatch(a -> "ROLE_DONANTE".equals(a.getAuthority()));
  }
}
