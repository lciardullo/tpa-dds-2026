package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.donacion.DonacionCreateRequest;
import ar.edu.utn.frba.dtos.donacion.DonacionResponse;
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
  public DonacionResponse create(@RequestBody DonacionCreateRequest request) {
    return donacionService.create(request);
  }

  @PutMapping
  public DonacionResponse update(@RequestBody DonacionUpdateRequest request) {
    return donacionService.update(request);
  }

  @GetMapping({"/donaciones"})
  public String saludar() {
    return "Hola desde el servicio de Donaciones.";
  }
}
