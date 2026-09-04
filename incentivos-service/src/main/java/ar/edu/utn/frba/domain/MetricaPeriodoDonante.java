package ar.edu.utn.frba.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="metrica_periodo_donante",
        uniqueConstraints = @UniqueConstraint(columnNames = {"donante_id", "periodo_anio", "periodo_mes"}))
public class MetricaPeriodoDonante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private Periodo periodo;

    @Column(name = "cantidad_donaciones")
    private int cantidadDonaciones;

    @Column(name = "cantidad_organizaciones_ayudadas")
    private int cantidadOrganizacionesAyudadas;

    @Column(name = "cantidad_categorias_donadas")
    private int cantidadCategoriasDonadas;

    @Column(name = "cantidad_bienes_donados")
    private int cantidadBienesDonados;

    @Column(name = "impacto_generado")
    private BigDecimal impactoGenerado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donante_id", nullable = false)
    private Donante donante;
}
