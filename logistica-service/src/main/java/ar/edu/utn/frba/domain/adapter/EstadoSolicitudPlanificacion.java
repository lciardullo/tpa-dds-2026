package ar.edu.utn.frba.domain.adapter;

import lombok.Getter;

@Getter
public class EstadoSolicitudPlanificacion {

    private final String requestId;
    private final String status;
    private final DatosRutasPlanificadas datosRutasPlanificadas;
    private final String error;

    public EstadoSolicitudPlanificacion(String requestId,
                                        String status,
                                        DatosRutasPlanificadas datosRutasPlanificadas,
                                        String error) {
        this.requestId = requestId;
        this.status = status;
        this.datosRutasPlanificadas = datosRutasPlanificadas;
        this.error = error;
    }
}
