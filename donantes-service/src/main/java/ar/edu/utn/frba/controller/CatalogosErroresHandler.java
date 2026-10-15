package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice(assignableTypes = {CategoriaController.class, RubroController.class})
public class CatalogosErroresHandler {
    @ExceptionHandler({BusinessException.class, IllegalArgumentException.class})
    public ResponseEntity<?> invalido(RuntimeException error) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", error.getMessage()));
    }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> inexistente(ResourceNotFoundException error) {
        return ResponseEntity.status(404).body(Map.of("mensaje", error.getMessage()));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> duplicado(DataIntegrityViolationException error) {
        return ResponseEntity.status(409).body(Map.of("mensaje", "Ya existe un registro con ese nombre. Elegí otro nombre."));
    }
}
