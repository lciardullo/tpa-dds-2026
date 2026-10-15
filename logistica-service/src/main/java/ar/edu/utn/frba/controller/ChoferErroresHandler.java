package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice(assignableTypes = ChoferController.class)
public class ChoferErroresHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> invalido(BusinessException error) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", error.getMessage()));
    }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<?> inexistente(ResourceNotFoundException error) {
        return ResponseEntity.status(404).body(Map.of("mensaje", error.getMessage()));
    }
}
