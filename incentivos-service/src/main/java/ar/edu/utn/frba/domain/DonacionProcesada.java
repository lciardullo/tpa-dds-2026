package ar.edu.utn.frba.domain;

import ar.edu.utn.frba.domain.enumeracion.EstadoDonacion;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class DonacionProcesada {

    private Long id;
    private Long donacionId;
    private Long donanteId;
    private Long organizacionId;
    private String categoriaDonacion;
    private int cantidadBienes;
    private BigDecimal valorEstimado;
    private EstadoDonacion estado;
    private LocalDateTime fechaDonacion;
}
