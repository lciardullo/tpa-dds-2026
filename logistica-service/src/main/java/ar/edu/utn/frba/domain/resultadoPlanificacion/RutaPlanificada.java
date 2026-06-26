package ar.edu.utn.frba.domain.resultadoPlanificacion;

import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class RutaPlanificada {

    private Long id;
    private String descripcion;
    private Long camionId;
    private Long choferId;
    private List<Entrega> entregas;
    private EstadoRuta estado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;

    public RutaPlanificada(String descripcion, Long camionId, Long choferId, List<Entrega> entregas) {
        this.descripcion = descripcion;
        this.camionId = camionId;
        this.choferId = choferId;
        this.entregas = new ArrayList<>(entregas);
        this.estado = EstadoRuta.PENDIENTE;
    }

    public void validarConsistencia() {
        if (entregas == null || entregas.isEmpty()) {
            throw new BusinessException("La ruta debe contener al menos una entrega.");
        }
        if (camion == null || chofer == null) {
            throw new BusinessException("La ruta debe tener un camión y un chofer asignados.");
        }
    }


    public void iniciar() {
        if (!this.estado.equals(EstadoRuta.PENDIENTE)) {
            throw new BusinessException("Solo se puede iniciar una ruta en estado PENDIENTE.");// [cite: 2]
        }

        this.entregas.forEach(Entrega::ponerEnTraslado);

        this.estado = EstadoRuta.EN_CURSO;
    }


    public void finalizar() {
        if (!this.estado.equals(EstadoRuta.EN_CURSO)) { // [cite: 3]
            throw new BusinessException("Solo se puede finalizar una ruta que esté EN_CURSO."); // [cite: 3]
        }
        this.estado = EstadoRuta.FINALIZADA;
    }
}
