package ar.edu.utn.frba.domain.resultadoPlanificacion;

import ar.edu.utn.frba.domain.camion.Camion;
import ar.edu.utn.frba.domain.chofer.Chofer;
import ar.edu.utn.frba.domain.entrega.Entrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.domain.enumeracion.EstadoRuta;
import ar.edu.utn.frba.exceptions.BusinessException;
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
    private Camion camion;
    private Chofer chofer;
    private List<Entrega> entregas;
    private EstadoRuta estado;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;

    public RutaPlanificada(Camion camion, List<Entrega> entregas) {
        this.camion = camion;
        this.entregas = new ArrayList<>(entregas);
        this.estado = EstadoRuta.PENDIENTE;
    }

    public void validarConsistencia() {
        if (entregas == null || entregas.isEmpty()) {
            throw new BusinessException("La ruta debe contener al menos una entrega.");
        }
        if (camion == null || chofer == null) {
            throw new BusinessException("La ruta debe tener un camion y un chofer asignados.");
        }
    }

    public void iniciar() {
        if (!this.estado.equals(EstadoRuta.PENDIENTE)) {
            throw new BusinessException("Solo se puede iniciar una ruta en estado PENDIENTE.");
        }
        this.estado = EstadoRuta.EN_CURSO;
        this.fechaInicio = LocalDateTime.now();
        this.fechaFin = null;
    }

    public void finalizar() {
        if (!this.estado.equals(EstadoRuta.EN_CURSO)) {
            throw new BusinessException("Solo se puede finalizar una ruta que este EN_CURSO.");
        }
        this.estado = EstadoRuta.FINALIZADA;
        this.fechaFin = LocalDateTime.now();
    }

    public void marcarEntregasComoReplanificables() {
        if (this.entregas == null || this.entregas.isEmpty()) {
            throw new BusinessException("La ruta no tiene entregas para replanificar.");
        }

        this.entregas.forEach(entrega -> {
            entrega.setEstado(EstadoEntrega.REPLANIFICABLE);
            entrega.setReplanificable(true);
            entrega.setFechaEntrega(null);
        });
    }

    public void marcarEntregaComoNoRecibida(Long entregaId, String motivo) {
        getEntregaOrThrow(entregaId).marcarComoNoRecibida(motivo);
    }

    public void volverEntregaAPendiente(Long entregaId) {
        getEntregaOrThrow(entregaId).volverAPendiente();
    }

    private Entrega getEntregaOrThrow(Long entregaId) {
        return this.entregas.stream()
                .filter(entrega -> entrega.getId() != null && entrega.getId().equals(entregaId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("No se encontro la entrega en la ruta"));
    }
}
