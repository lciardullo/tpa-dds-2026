package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dto.request.PublicarInsigniaRequest;
import ar.edu.utn.frba.service.publicacion.PublicacionInsigniaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/publicaciones")
public class PublicacionInsigniaController {

    private final PublicacionInsigniaService service;

    public PublicacionInsigniaController(
            PublicacionInsigniaService service
    ) {

        this.service = service;
    }

    @PostMapping("/insignia")
    @ResponseStatus(HttpStatus.OK)
    public String publicarInsignia(
            @RequestBody
            PublicarInsigniaRequest request
    ) {

        service.publicarInsignia(
                request.usuario,
                request.insignia
        );

        return "Publicacion enviada correctamente";
    }
}