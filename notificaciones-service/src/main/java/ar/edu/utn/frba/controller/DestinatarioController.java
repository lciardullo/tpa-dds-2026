package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.domain.notificacion.Destinatario;
import ar.edu.utn.frba.dtos.notificacion.DestinatarioCreateRequest;
import ar.edu.utn.frba.service.destinatario.DestinatarioService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/destinatarios")
public class DestinatarioController {

  private final DestinatarioService destinatarioService;

  public DestinatarioController(DestinatarioService destinatarioService) {
    this.destinatarioService = destinatarioService;
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  @FlowLog(event = "recipient.created", value = "Destinatario creado")
  public ResponseEntity<Destinatario> crear(@RequestBody DestinatarioCreateRequest request) {
    Destinatario creado = destinatarioService.crear(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(creado);
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  public List<Destinatario> listar() {
    return destinatarioService.listar();
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  @FlowLog(event = "recipient.deleted", value = "Destinatario eliminado")
  public ResponseEntity<Void> eliminar(@PathVariable String id) {
    destinatarioService.eliminar(id);
    return ResponseEntity.noContent().build();
  }
  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  @FlowLog(event = "recipient.updated", value = "Destinatario actualizado")
  public ResponseEntity<Destinatario> actualizar(@PathVariable String id,
                                                 @RequestBody DestinatarioCreateRequest request) {
    Destinatario actualizado = destinatarioService.actualizar(id, request);
    return ResponseEntity.ok(actualizado);
  }

}
