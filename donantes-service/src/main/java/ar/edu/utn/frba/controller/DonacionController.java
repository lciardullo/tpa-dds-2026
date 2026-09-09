package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.donacion.*;
import ar.edu.utn.frba.service.donacionService.Interface.DonacionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donaciones")
public class DonacionController {

  private final DonacionService donacionService;

  public DonacionController(DonacionService donacionService) {
    this.donacionService = donacionService;
  }

  @GetMapping
  public List<DonacionResponse> getAll() {
    return donacionService.findAll();
  }

  @GetMapping({"/{id}"})
  public DonacionResponse getById(@PathVariable Long id) {
    return donacionService.findById(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public List<DonacionSegmentadaResponse> create(@RequestBody DonacionCreateRequest request) {
    return donacionService.create(request);
  }

  @PutMapping
  public DonacionResponse update(@RequestBody DonacionUpdateRequest request) {
    return donacionService.update(request);
  }

  @DeleteMapping({"/{id}"})
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable long id) {
    donacionService.deleteById(id);
  }

  @GetMapping({"/donaciones"})
  public String saludar() {
    return "Hola desde el servicio de Donaciones.";
  }

  @PatchMapping("/segmentadas/{id}/lista-para-entregar")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void marcarListaParaEntregar(@PathVariable Long id) {
    donacionService.marcarListaParaEntregar(id);
  }

  @PatchMapping("/segmentadas/{id}/en-traslado")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void marcarEnTraslado(@PathVariable Long id) {
    donacionService.marcarEnTraslado(id);
  }

  @PatchMapping("/segmentadas/{id}/entregada")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void marcarEntregada(@PathVariable Long id) {
    donacionService.marcarEntregada(id);
  }

  @PatchMapping("/segmentadas/{id}/entrega-fallida")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void marcarEntregaFallida(@PathVariable Long id) {
    donacionService.marcarEntregaFallida(id);
  }

  @PatchMapping("/segmentadas/{id}/en-deposito")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void marcarEnDeposito(@PathVariable Long id) {
    donacionService.marcarEnDeposito(id);
  }

  @PatchMapping("/segmentadas/{id}/replanificar")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void replanificar(@PathVariable Long id) {
    donacionService.replanificar(id);
  }

  @GetMapping("/segmentadas/asignadas")
  public List<DonacionAsignadaResponse> getSegmentadasAsignadas() {
    return donacionService.findSegmentadasAsignadas();
  }

}
