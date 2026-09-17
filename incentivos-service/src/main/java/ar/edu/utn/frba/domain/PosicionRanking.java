package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="posicion_ranking")
public class PosicionRanking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private int posicion;

    @Column(name="donante_id", nullable = false)
    private UUID donanteId;

    @Column(name="nombre_usuario")
    private String nombreUsuario;

    @Column(name="misiones_cumplidas_en_periodo")
    private int misionesCumplidasEnPeriodo;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "categoria_al_cierre")
    private CategoriaDonante categoriaAlCierre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ranking_id", nullable = false)
    private RankingDonantes ranking;

    public PosicionRanking(
            int posicion,
            UUID donanteId,
            String nombreUsuario,
            int misionesCumplidasEnPeriodo,
            CategoriaDonante categoriaAlCierre
    ) {
        this.posicion = posicion;
        this.donanteId = donanteId;
        this.nombreUsuario = nombreUsuario;
        this.misionesCumplidasEnPeriodo = misionesCumplidasEnPeriodo;
        this.categoriaAlCierre = categoriaAlCierre;
    }
}
