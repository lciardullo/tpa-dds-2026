package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.exceptions.BusinessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice(assignableTypes = {DonantePersonaController.class, ImportacionDonanteController.class})
public class DonantePersonaErroresHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> conflicto(BusinessException error) {
        return ResponseEntity.status(409).body(Map.of("mensaje", error.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> invalido(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", error.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> integridad(DataIntegrityViolationException error) {
        return ResponseEntity.status(409).body(Map.of("mensaje", "No se pudo guardar: el DNI u otro dato único ya está registrado. Revisá los datos."));
    }
}
