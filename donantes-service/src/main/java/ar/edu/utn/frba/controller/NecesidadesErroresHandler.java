package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice(assignableTypes = {NecesidadExtraordinariaController.class, NecesidadRecurrenteController.class})
public class NecesidadesErroresHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datosInvalidos(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", exception.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> noEncontrada(ResourceNotFoundException exception) {
        return ResponseEntity.status(404).body(Map.of("mensaje", exception.getMessage()));
    }
}
