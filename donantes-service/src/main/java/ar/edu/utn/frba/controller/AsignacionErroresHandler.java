package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice(assignableTypes = {AsignacionDeDonacionesController.class, EntidadBeneficiariaController.class})
public class AsignacionErroresHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, String>> conflicto(BusinessException exception) {
        return ResponseEntity.status(409).body(Map.of("mensaje", exception.getMessage()));
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> noEncontrado(ResourceNotFoundException exception) {
        return ResponseEntity.status(404).body(Map.of("mensaje", exception.getMessage()));
    }
}
