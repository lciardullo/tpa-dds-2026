package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.ruta.RutaCreateRequest;
import ar.edu.utn.frba.dtos.ruta.ActualizarEntregaRequest;
import ar.edu.utn.frba.dtos.ruta.ActualizarEstadoRutaRequest;
import ar.edu.utn.frba.dtos.ruta.RutaResponse;
import ar.edu.utn.frba.dtos.ruta.RutaUpdateRequest;
import ar.edu.utn.frba.service.rutaService.Interface.RutaService;
import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/api/v1/rutas")
public class RutaController {

    private static final Logger log = LoggerFactory.getLogger(RutaController.class);

    private final RutaService rutaService;

    public RutaController(RutaService rutaService) {
        this.rutaService = rutaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CHOFER', 'SERVICE')")
    public List<RutaResponse> getAllRutas() {
        return rutaService.findAllRutas();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CHOFER', 'SERVICE')")
    public RutaResponse getRutaById(@PathVariable Long id) {
        return rutaService.findRutaById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "route.created", value = "Ruta creada")
    public RutaResponse createRuta(@RequestBody RutaCreateRequest request) {
        return rutaService.createRuta(request);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "route.updated", value = "Ruta actualizada")
    public RutaResponse updateRuta(@RequestBody RutaUpdateRequest request) {
        return rutaService.updateRuta(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "route.deleted", value = "Ruta eliminada")
    public void deleteRuta(@PathVariable Long id) {
        rutaService.deleteRutaById(id);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE') or hasAuthority('INICIAR_RUTA')")
    @FlowLog(event = "route.state.updated", value = "Estado de ruta actualizado")
    public RutaResponse actualizarEstadoRuta(@PathVariable Long id,
                                             @RequestBody(required = false) ActualizarEstadoRutaRequest request) {
        try {
            return rutaService.actualizarEstadoRuta(id, request);
        } catch (BusinessException exception) {
            log.error("No se pudo actualizar el estado de la ruta {}: {}", id, exception.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    public record AsignarChoferRequest(Long choferId) { }

    @PatchMapping("/{id}/chofer")
    @PreAuthorize("hasRole('ADMIN')")
    @FlowLog(event = "route.driver.assigned", value = "Chofer asignado a la ruta")
    public RutaResponse asignarChofer(@PathVariable Long id, @RequestBody AsignarChoferRequest request) {
        try {
            return rutaService.asignarChofer(id, request.choferId());
        } catch (BusinessException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }

    @PatchMapping("/{rutaId}/entregas/{entregaId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE') or hasAnyAuthority('CONFIRMAR_RECEPCION', 'INICIAR_RUTA')")
    @FlowLog(event = "route.delivery.updated", value = "Estado de entrega de la ruta actualizado")
    public RutaResponse actualizarEntrega(@PathVariable Long rutaId,
                                          @PathVariable Long entregaId,
                                          @RequestBody(required = false) ActualizarEntregaRequest request) {
        boolean contieneFotos = request != null && ((request.fotos() != null && !request.fotos().isEmpty())
                || Boolean.TRUE.equals(request.fotosPublicas())
                || request.comprobanteUrl() != null && !request.comprobanteUrl().isBlank());
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (request != null && request.accion() != null && request.accion().name().startsWith("RESOLVER_")
                && (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo administración puede resolver una entrega en revisión");
        }
        if (request != null && request.accion() == ar.edu.utn.frba.dtos.ruta.AccionEntrega.CONFIRMAR_RECEPCION
                && (auth == null || auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_SERVICE")))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "La recepción se confirma desde el portal de la entidad beneficiaria");
        }
        // El portal de la entidad valida pertenencia antes de enviar sus fotos con el token interno.
        if (contieneFotos && (auth == null || auth.getAuthorities().stream().noneMatch(a ->
                a.getAuthority().equals("ROLE_SERVICE")))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Las fotos de recepción las carga la entidad beneficiaria");
        }
        try {
            return rutaService.actualizarEntrega(rutaId, entregaId, request);
        } catch (BusinessException exception) {
            log.error("No se pudo actualizar la entrega {} de la ruta {}: {}", entregaId, rutaId, exception.getMessage());
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage(), exception);
        }
    }
}
