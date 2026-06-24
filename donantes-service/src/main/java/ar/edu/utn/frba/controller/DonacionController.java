package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.donacion.DonacionCreateRequest;
import ar.edu.utn.frba.dtos.donacion.DonacionResponse;
import ar.edu.utn.frba.dtos.donacion.DonacionSegmentadaResponse;
import ar.edu.utn.frba.dtos.donacion.DonacionUpdateRequest;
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

}
