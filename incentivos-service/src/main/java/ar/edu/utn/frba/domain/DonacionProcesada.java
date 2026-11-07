package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.EstadoDonacion;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="donacion_procesada", indexes = @Index(name = "idx_donacion_historial", columnList = "donante_id_externo,estado,fecha_donacion"))
public class DonacionProcesada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "donacion_id_externa")
    private Long donacionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donante_id_interno", nullable = false)
    private Donante donante;

    @Column(name = "donante_id_externo", nullable = false)
    private UUID donanteId;

    @Column(name = "organizacion_id_externa")
    private Long organizacionId;

    @Column(name = "categoria_donacion")
    private String categoriaDonacion;

    @Column(name = "cantidad_bienes")
    private int cantidadBienes;

    @Column(name = "valor_estimado")
    private BigDecimal valorEstimado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoDonacion estado;

    @Column(name = "fecha_donacion", nullable = false)
    private LocalDateTime fechaDonacion;
}
