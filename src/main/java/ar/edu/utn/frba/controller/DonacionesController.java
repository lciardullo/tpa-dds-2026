package ar.edu.utn.frba.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DonacionesController {

  @GetMapping({"/"})
  public String status() {
    return "ok";
  }


  @GetMapping({"/donaciones"})
  public String saludar() {
    return "Hola desde el servicio de Donaciones.";
  }
}
