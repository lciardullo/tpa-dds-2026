package ar.edu.utn.frba.frontend.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.Map;

@ControllerAdvice(annotations = org.springframework.stereotype.Controller.class)
public class PaginacionAdvice {
    @ModelAttribute("parametrosPaginacion")
    public Map<String, String[]> consulta(HttpServletRequest request) {
        return "GET".equals(request.getMethod()) ? request.getParameterMap() : Map.of();
    }
}
