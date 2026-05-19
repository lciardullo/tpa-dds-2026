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
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public void actualizarCategoria() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }

    public ProgresoMision obtenerMisionActual() {
        throw new UnsupportedOperationException("Metodo sin implementar");
    }
}
