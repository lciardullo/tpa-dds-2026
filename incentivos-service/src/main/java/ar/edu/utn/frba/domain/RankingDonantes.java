package ar.edu.utn.frba.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="ranking_donantes")
public class RankingDonantes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    private Periodo periodo;

    @Column(name= "fecha_generacion")
    private LocalDateTime generadoEn;

    @OneToMany(mappedBy = "ranking", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<PosicionRanking> posiciones = new ArrayList<>();



    public RankingDonantes(Periodo periodo, LocalDateTime generadoEn, List<PosicionRanking> posiciones) {
        this.periodo = periodo;
        this.generadoEn = generadoEn;
        setPosiciones(posiciones);
    }

    public void setPosiciones(List<PosicionRanking> posiciones) {
        this.posiciones.clear();
        if (posiciones == null) {
            return;
        }
        posiciones.forEach(this::agregarPosicion);
    }

    public void agregarPosicion(PosicionRanking posicion) {
        this.posiciones.add(posicion);
        posicion.setRanking(this);
    }

    public List<PosicionRanking> obtenerTopTres() {

        if (this.posiciones == null) {
            return List.of();
        }

        return this.posiciones.stream()
                .limit(3)
                .toList();
    }
}
