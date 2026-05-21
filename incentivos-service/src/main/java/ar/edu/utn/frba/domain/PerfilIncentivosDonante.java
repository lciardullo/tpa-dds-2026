package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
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
                progreso -> progresso
                        .getMision()
                        .actualizarProgreso(progreso, donacion)
        );

        this.ultimaActualizacion = LocalDateTime.now();
    }

    public void actualizarCategoria() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public ProgresoMision obtenerMisionActual() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }
}
