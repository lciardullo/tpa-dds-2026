package ar.edu.utn.frba.domain.insignia;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class InsigniaObtenida {

    private Long id;
    private Boolean visible;
    private LocalDateTime obtenidaEn;

    public void hacerVisible() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public void ocultar() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }
}
