package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.insignia.InsigniaObtenida;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

@Getter
@Setter
public class Donante {

    private Long id;
    private Long donanteId;
    private TipoDonante tipoDonante;
    private CategoriaDonante categoriaActual;

    private MedioContacto medioPreferido;
    private String nombre;
    private List<MedioContacto> mediosContacto = new ArrayList<>();

    private int totalDonacionesHistoricas;
    private int totalOrganizacionesAyudadas;
    private int totalMisionesCumplidas;

    private BigDecimal impactoAcumulado;

    private LocalDateTime ultimaActualizacion;

    private List<DonacionProcesada> donaciones
            = new ArrayList<>();

    private List<MetricaPeriodoDonante> metricasPeriodo
            = new ArrayList<>();

    private List<ComparacionMensualDonante>
            comparacionesMensuales
            = new ArrayList<>();

    private List<IndicadorImpacto>
            indicadoresImpacto
            = new ArrayList<>();

    private List<ProgresoMision>
            progresosMisiones
            = new ArrayList<>();

    private List<InsigniaObtenida>
            insigniasObtenidas
            = new ArrayList<>();

    public void actualizarAnalitica(
            DonacionProcesada donacion
    ) {

        this.donaciones.add(donacion);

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

        this.actualizarCategoria();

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

                            this.insigniasObtenidas
                                    .add(nueva);
                        }
                    }
                }
        );
    }

    public boolean actualizarCategoria() {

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

        if (misionesCompletadas >= 10) {

            this.categoriaActual =
                    CategoriaDonante.TRANSFORMADOR;

        } else if (misionesCompletadas >= 5) {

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
