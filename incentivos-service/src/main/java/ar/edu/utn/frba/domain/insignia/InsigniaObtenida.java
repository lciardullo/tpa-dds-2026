package ar.edu.utn.frba.domain.insignia;

import ar.edu.utn.frba.domain.Donante;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name= "insignia_obtenida")
@NoArgsConstructor
public class InsigniaObtenida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "visible", nullable = false)
    private Boolean visible;

    @Column(name="fecha_obtencion")
    private LocalDateTime obtenidaEn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="insignia_id", nullable = false)
    private Insignia insignia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donante_id", nullable = false)
    private Donante donante;

    public void hacerVisible() {
        this.visible = true;
    }

    public void ocultar() {
        this.visible = false;
    }
}
