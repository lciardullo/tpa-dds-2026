package ar.edu.utn.frba.domain.mision;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name="progreso_mision")
public class ProgresoMision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "valor_actual")
    private int valorActual;

    @Column
    private int objetivo;

    @Enumerated(value = EnumType.STRING)
    @Column(name = "estado")
    private EstadoProgresoMision estado;

    @Column(name = "fecha_inicio")
    private LocalDateTime iniciadaEn;

    @Column(name = "fecha_completada")
    private LocalDateTime completadaEn;

    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    @ElementCollection
    @CollectionTable(name = "categoria_donada_progreso_mision", joinColumns = @JoinColumn(name = "progreso_mision_id"))
    @Column(name = "categoria_donada")
    private Set<String> categoriasDonadas = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mision_id", nullable=false)
    private Mision mision;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donante_id", nullable = false)
    private Donante donante;

    public void incrementar() {
        incrementar(LocalDateTime.now());
    }

    public void incrementar(LocalDateTime fechaActualizacion) {
        this.valorActual++;
        this.ultimaActualizacion = fechaActualizacion;
    }

    public void completar() {
        completar(LocalDateTime.now());
    }

    public void completar(LocalDateTime fechaCompletada) {
        this.estado = EstadoProgresoMision.COMPLETADA;
        this.completadaEn = fechaCompletada;
    }

    public void resetear() {
        this.valorActual = 0;
    }

    public void bloquear() {
        if (estado == EstadoProgresoMision.COMPLETADA) return;
        estado = EstadoProgresoMision.BLOQUEADA;
    }

    public void desbloquear() {
        if (estado != EstadoProgresoMision.EN_PROGRESO) iniciadaEn = LocalDateTime.now();
        estado = EstadoProgresoMision.EN_PROGRESO;
    }

    public int calcularRestante() {
        return objetivo - valorActual;
    }
}
