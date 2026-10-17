package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.insignia.Insignia;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="mision")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo_mision")
public abstract class Mision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column
    protected String nombre;

    @Column(columnDefinition = "TEXT")
    protected String descripcion;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "categoria_donante")
    protected CategoriaDonante categoria;

    @Column
    protected int orden;

    @Column
    protected int objetivo;

    @Column
    protected Boolean activa;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean eliminada;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JoinColumn(name = "insignia_id", nullable = false, unique = true)
    private Insignia insignia;

    public abstract void actualizarProgreso(
            ProgresoMision progreso,
            DonacionProcesada donacion
    );

    public boolean fueCumplida(ProgresoMision progreso) {
        return progreso.getValorActual() >= objetivo;
    }
}
