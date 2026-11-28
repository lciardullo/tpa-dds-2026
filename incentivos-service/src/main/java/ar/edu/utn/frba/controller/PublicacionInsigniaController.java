package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.observability.FlowLog;
import ar.edu.utn.frba.dto.request.PublicarInsigniaRequest;
import ar.edu.utn.frba.service.publicacion.PublicacionInsigniaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    @FlowLog(event = "badge.published", value = "Publicación de insignia confirmada")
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

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<String> publicacionFallida() {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body("No se pudo confirmar la publicacion en Discord");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> datosInvalidos(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
