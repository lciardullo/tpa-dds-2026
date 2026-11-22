package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dtos.donacion.*;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donaciones")
public class DonacionController {

  private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DonacionController.class);
  private final DonacionService donacionService;

  public DonacionController(DonacionService donacionService) {
    this.donacionService = donacionService;
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<java.util.Map<String, String>> datosInvalidos(IllegalArgumentException exception) {
    return ResponseEntity.badRequest().body(java.util.Map.of("mensaje", exception.getMessage()));
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  public List<DonacionResponse> getAll() {
    return donacionService.findAll();
  }

  @GetMapping({"/{id}"})
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  public DonacionResponse getById(@PathVariable Long id) {
    return donacionService.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('CREAR_DONACIONES')")
  public List<DonacionSegmentadaResponse> create(@RequestBody DonacionCreateRequest request) {
    var resultado = donacionService.create(request);
    log.info("Donación {} creada para el donante {}, con {} segmentos",
        resultado.isEmpty() ? null : resultado.getFirst().idDonacion(), request.idDonante(), resultado.size());
    return resultado;
  }

  @PutMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('EDITAR_DONACIONES')")
  @FlowLog(event = "donation.updated", value = "Donación actualizada")
  public DonacionResponse update(@RequestBody DonacionUpdateRequest request) {
    return donacionService.update(request);
  }

  @DeleteMapping({"/{id}"})
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('ELIMINAR_DONACIONES')")
  @FlowLog(event = "donation.deleted", value = "Donación eliminada")
  public void delete(@PathVariable long id) {
    donacionService.deleteById(id);
  }

  @GetMapping({"/donaciones"})
  @PreAuthorize("hasRole('ADMIN')")
  public String saludar() {
    return "Hola desde el servicio de Donaciones.";
  }

  @PatchMapping("/segmentadas/{id}/lista-para-entregar")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('SERVICE')")
  @FlowLog(event = "donation.ready", value = "Donación lista para entregar")
  public void marcarListaParaEntregar(@PathVariable Long id) {
    donacionService.marcarListaParaEntregar(id);
  }

  @PatchMapping("/segmentadas/{id}/vencida")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('ADMIN')")
  @FlowLog(event = "donation.expired", value = "Donación vencida")
  public void marcarVencida(@PathVariable Long id) {
    donacionService.marcarVencida(id);
  }

  public record FotoRequest(String fotoUrl) {}
  @PatchMapping("/segmentadas/{id}/foto")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('ADMIN')")
  @FlowLog(event = "donation.photo.updated", value = "Foto de donación actualizada")
  public void actualizarFoto(@PathVariable Long id, @RequestBody FotoRequest request) { donacionService.actualizarFoto(id, request.fotoUrl()); }

  @PatchMapping("/segmentadas/{id}/en-traslado")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('SERVICE')")
  @FlowLog(event = "donation.in_transit", value = "Donación en traslado")
  public void marcarEnTraslado(@PathVariable Long id) {
    donacionService.marcarEnTraslado(id);
  }

  @PatchMapping("/segmentadas/{id}/entregada")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('SERVICE')")
  @FlowLog(event = "donation.delivered", value = "Donación entregada")
  public void marcarEntregada(@PathVariable Long id) {
    donacionService.marcarEntregada(id);
  }

  @PatchMapping("/segmentadas/{id}/entrega-fallida")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('SERVICE')")
  @FlowLog(event = "donation.delivery.failed", value = "Entrega de donación fallida")
  public void marcarEntregaFallida(@PathVariable Long id) {
    donacionService.marcarEntregaFallida(id);
  }

  @PatchMapping("/segmentadas/{id}/en-deposito")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('SERVICE')")
  @FlowLog(event = "donation.in_depot", value = "Donación en depósito")
  public void marcarEnDeposito(@PathVariable Long id) {
    donacionService.marcarEnDeposito(id);
  }

  @PatchMapping("/segmentadas/{id}/replanificar")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @PreAuthorize("hasRole('SERVICE')")
  @FlowLog(event = "donation.rescheduled", value = "Donación preparada para replanificar")
  public void replanificar(@PathVariable Long id) {
    donacionService.replanificar(id);
  }

  @GetMapping("/segmentadas/asignadas")
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  public List<DonacionAsignadaResponse> getSegmentadasAsignadas() {
    return donacionService.findSegmentadasAsignadas();
  }

  @GetMapping("/segmentadas/{id}")
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  public DonacionSegmentadaResponse getSegmentadaById(@PathVariable Long id) {
    return donacionService.findSegmentadaById(id);
  }

  @GetMapping("/segmentadas")
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  public List<DonacionSegmentadaVistaResponse> getSegmentadas() {
    return donacionService.findSegmentadas();
  }

  @GetMapping("/segmentadas/pagina")
  @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
  public org.springframework.data.domain.Slice<DonacionSegmentadaVistaResponse> paginaPortal(
      @RequestParam(required = false) java.util.UUID donanteId, @RequestParam(required = false) Long entidadId,
      @RequestParam(required = false) String estado, @RequestParam(required = false) String categoria,
      @RequestParam org.springframework.util.MultiValueMap<String, String> filtros,
      @RequestParam(defaultValue = "") String buscar,
      @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "20") int tamanio) {
    return donacionService.paginaPortal(donanteId, entidadId, estado, categoria,
        filtros.getOrDefault("subcategoria", List.of()), buscar, pagina, tamanio);
  }

}
