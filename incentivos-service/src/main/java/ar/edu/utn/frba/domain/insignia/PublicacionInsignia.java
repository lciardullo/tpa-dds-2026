package ar.edu.utn.frba.domain.insignia;

import ar.edu.utn.frba.domain.enumeracion.EstadoPublicacion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "publicacion_insignia")
@NoArgsConstructor
public class PublicacionInsignia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String textoDescriptivo;

    @Column(name = "imagen_generada_url")
    private String imagenGeneradaUrl;

    @Column(name="red_social")
    private String redSocial;

    @Enumerated(value = EnumType.STRING)
    private EstadoPublicacion estado;

    @Column(name="fecha_creacion")
    private LocalDateTime creadaEn;

    @Column(name = "fecha_publicacion")
    private LocalDateTime publicadaEn;

    @Column(name = "proximo_intento")
    private Instant proximoIntento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "insignia_obtenida_id", nullable = false)
    private InsigniaObtenida insigniaObtenida;


    public void marcarProcesando() {

        this.estado = EstadoPublicacion.PROCESANDO;
    }

    public void marcarPublicada() {

        this.estado = EstadoPublicacion.PUBLICADA;
        this.publicadaEn = LocalDateTime.now();
    }

    public void marcarFallida() {

        this.estado = EstadoPublicacion.FALLIDA;
    }
}
