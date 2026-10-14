package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.insignia.InsigniaObtenida;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "donante")
@NoArgsConstructor
public class Donante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "donante_id_interno")
    private Long id;

    @Column(name = "donante_id", unique = true, nullable = false)
    private UUID donanteId;

    @Column(name = "ultima_version_perfil", nullable = false)
    private long ultimaVersionPerfil;

    @Enumerated(value=EnumType.STRING)
    @Column(name = "tipo_donante", nullable = false)
    private TipoDonante tipoDonante;

    @Enumerated(value=EnumType.STRING)
    @Column(name = "categoria_actual", nullable = false)
    private CategoriaDonante categoriaActual;

    @Embedded
    private MedioContacto medioPreferido;

    @Column
    private String nombre;

    @Column(name = "total_donaciones_historicas")
    private int totalDonacionesHistoricas;

    @Column(name = "total_organizaciones_ayudadas")
    private int totalOrganizacionesAyudadas;

    @Column(name = "total_misiones_cumplidas")
    private int totalMisionesCumplidas;

    @Column(name = "impacto_acumulado")
    private BigDecimal impactoAcumulado;

    @Column(name = "ultima_actualizacion")
    private LocalDateTime ultimaActualizacion;

    @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<DonacionProcesada> donaciones
            = new ArrayList<>();

    @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<MetricaPeriodoDonante> metricasPeriodo
            = new ArrayList<>();

    @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ProgresoMision>
            progresosMisiones
            = new ArrayList<>();

    @OneToMany(mappedBy = "donante", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<InsigniaObtenida>
            insigniasObtenidas
            = new ArrayList<>();

    public void actualizarAnalitica(
            DonacionProcesada donacion
    ) {

        agregarDonacion(donacion);

        this.totalDonacionesHistoricas++;
        this.totalOrganizacionesAyudadas =
                (int) this.donaciones.stream()
                        .map(DonacionProcesada::getOrganizacionId)
                        .filter(organizacionId -> organizacionId != null)
                        .distinct()
                        .count();

        if (this.impactoAcumulado == null) {
            this.impactoAcumulado = BigDecimal.ZERO;
        }

        this.impactoAcumulado =
                this.impactoAcumulado.add(
                        donacion.getValorEstimado()
                );

        if (this.progresosMisiones != null) {

            this.progresosMisiones.forEach(
                    progreso -> progreso
                            .getMision()
                            .actualizarProgreso(
                                    progreso,
                                    donacion
                            )
            );
        }

        this.verificarMisionesCompletadas();

        this.ultimaActualizacion =
                LocalDateTime.now();
    }

    public void verificarMisionesCompletadas() {

        if (this.progresosMisiones == null
                || this.insigniasObtenidas == null) {
            return;
        }

        this.progresosMisiones.forEach(
                progreso -> {

                    if (progreso.getEstado()
                            == EstadoProgresoMision.COMPLETADA) {

                        boolean yaTiene =
                                this.insigniasObtenidas
                                        .stream()
                                        .anyMatch(
                                                insignia ->
                                                        insignia
                                                                .getInsignia()
                                                                .equals(
                                                                        progreso
                                                                                .getMision()
                                                                                .getInsignia()
                                                                )
                                        );

                        if (!yaTiene) {

                            InsigniaObtenida nueva =
                                    new InsigniaObtenida();

                            nueva.setInsignia(
                                    progreso
                                            .getMision()
                                            .getInsignia()
                            );

                            nueva.setObtenidaEn(
                                    LocalDateTime.now()
                            );

                            nueva.setVisible(true);

                            agregarInsigniaObtenida(nueva);
                        }
                    }
                }
        );
    }

    public void agregarDonacion(DonacionProcesada donacion) {
        this.donaciones.add(donacion);
        donacion.setDonante(this);
    }

    public void agregarMetricaPeriodo(MetricaPeriodoDonante metrica) {
        this.metricasPeriodo.add(metrica);
        metrica.setDonante(this);
    }

    public void agregarProgresoMision(ProgresoMision progreso) {
        this.progresosMisiones.add(progreso);
        progreso.setDonante(this);
    }

    public void agregarInsigniaObtenida(InsigniaObtenida insigniaObtenida) {
        this.insigniasObtenidas.add(insigniaObtenida);
        insigniaObtenida.setDonante(this);
    }

    public boolean recalcularCategoria() {

        if (this.progresosMisiones == null) {
            return false;
        }

        long misionesCompletadas =
                this.progresosMisiones.stream()
                        .filter(
                                progreso ->
                                        progreso.getEstado()
                                                == EstadoProgresoMision.COMPLETADA
                        )
                        .count();

        this.totalMisionesCumplidas =
                (int) misionesCompletadas;

        CategoriaDonante categoriaAnterior =
                this.categoriaActual;

        if (misionesCompletadas >= 3) {

            this.categoriaActual =
                    CategoriaDonante.TRANSFORMADOR;

        } else if (misionesCompletadas >= 2) {

            this.categoriaActual =
                    CategoriaDonante.SOSTENEDOR;

        } else {

            this.categoriaActual =
                    CategoriaDonante.COLABORADOR;
        }

        return categoriaAnterior
                != this.categoriaActual;
    }

    public ProgresoMision obtenerMisionActual() {

        if (this.progresosMisiones == null) {
            return null;
        }

        return this.progresosMisiones.stream()
                .filter(
                        progreso ->
                                progreso.getEstado()
                                        != EstadoProgresoMision.COMPLETADA
                )
                .findFirst()
                .orElse(null);
    }
}
