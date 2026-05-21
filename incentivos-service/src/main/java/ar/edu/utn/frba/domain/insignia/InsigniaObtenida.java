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

    private Insignia insignia;

    public void hacerVisible() {
        this.visible = true;
    }

    public void ocultar() {
        this.visible = false;
    }
}