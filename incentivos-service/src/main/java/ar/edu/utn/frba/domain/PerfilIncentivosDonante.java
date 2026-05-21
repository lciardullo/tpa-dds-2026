package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.enumeracion.EstadoProgresoMision;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.insignia.InsigniaObtenida;
import ar.edu.utn.frba.domain.mision.ProgresoMision;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class PerfilIncentivosDonante {

    private Long id;
    private Long donanteId;
    private String nombreUsuario;
    private TipoDonante tipoDonante;
    private CategoriaDonante categoriaActual;
    private int totalDonacionesHistoricas;
    private int totalOrganizacionesAyudadas;
    private int totalMisionesCumplidas;
    private BigDecimal impactoAcumulado;
    private LocalDateTime ultimaActualizacion;

    private List<DonacionProcesada> donaciones;
    private List<MetricaPeriodoDonante> metricasPeriodo;
    private List<ComparacionMensualDonante> comparacionesMensuales;
    private List<IndicadorImpacto> indicadoresImpacto;
    private List<ProgresoMision> progresosMisiones;
    private List<InsigniaObtenida> insigniasObtenidas;

    public void actualizarAnalitica(DonacionProcesada donacion) {

        this.totalDonacionesHistoricas++;

        if (this.impactoAcumulado == null) {
            this.impactoAcumulado = BigDecimal.ZERO;
        }

        this.impactoAcumulado =
                this.impactoAcumulado.add(
                        donacion.getValorEstimado()
                );

        this.progresosMisiones.forEach(
                progreso -> progreso
                        .getMision()
                        .actualizarProgreso(progreso, donacion)
        );

        this.verificarMisionesCompletadas();
        this.actualizarCategoria();
        this.ultimaActualizacion = LocalDateTime.now();
    }

    public void verificarMisionesCompletadas() {

        this.progresosMisiones.forEach(progreso -> {

            if (progreso.getEstado()
                    == EstadoProgresoMision.COMPLETADA) {

                boolean yaTiene =
                        this.insigniasObtenidas.stream()
                                .anyMatch(insignia ->
                                        insignia.getInsignia()
                                                .equals(
                                                        progreso.getMision()
                                                                .getInsignia()
                                                )
                                );

                if (!yaTiene) {

                    InsigniaObtenida nueva =
                            new InsigniaObtenida();

                    nueva.setInsignia(
                            progreso.getMision()
                                    .getInsignia()
                    );

                    nueva.setObtenidaEn(
                            LocalDateTime.now()
                    );

                    nueva.setVisible(true);

                    this.insigniasObtenidas.add(nueva);
                }
            }
        });
    }

    public void actualizarCategoria() {

        long misionesCompletadas =
                this.progresosMisiones.stream()
                        .filter(progreso ->
                                progreso.getEstado()
                                        == EstadoProgresoMision.COMPLETADA
                        )
                        .count();

        this.totalMisionesCumplidas =
                (int) misionesCompletadas;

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
    }

    public ProgresoMision obtenerMisionActual() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }
}