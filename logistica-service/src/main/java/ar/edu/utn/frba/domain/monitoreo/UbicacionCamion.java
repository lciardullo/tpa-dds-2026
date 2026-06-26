package ar.edu.utn.frba.domain.monitoreo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UbicacionCamion {

    private Long id;
    private Long camionId;
    private Double latitud;
    private Double longitud;
    private Double velocidadKmh;
    private LocalDateTime fechaHoraRecepcion;
    private LocalDateTime fechaHoraReporte;

    public UbicacionCamion(Long camionId,
                           Double latitud,
                           Double longitud,
                           Double velocidadKmh,
                           LocalDateTime fechaHoraReporte) {
        this.camionId = camionId;
        this.latitud = latitud;
        this.longitud = longitud;
        this.velocidadKmh = velocidadKmh;
        this.fechaHoraReporte = fechaHoraReporte;
        this.fechaHoraRecepcion = LocalDateTime.now();
    }
}
