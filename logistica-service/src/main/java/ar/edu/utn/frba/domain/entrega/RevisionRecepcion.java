package ar.edu.utn.frba.domain.entrega;

import dev.morphia.annotations.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor
public class RevisionRecepcion {
    private LocalDateTime fechaReclamo;
    private String motivo;
    private String estadoAnterior;
    private LocalDateTime fechaEntregaChofer;
    private List<String> fotos;
    private String comprobanteUrl;
    private String resolucion;
    private String motivoResolucion;
    private LocalDateTime fechaResolucion;

    public RevisionRecepcion(String motivo, Entrega entrega) {
        this.fechaReclamo = LocalDateTime.now();
        this.motivo = motivo;
        this.estadoAnterior = entrega.getEstado().name();
        this.fechaEntregaChofer = entrega.getFechaEntrega();
        this.fotos = entrega.getFotos() == null ? List.of() : List.copyOf(entrega.getFotos());
        this.comprobanteUrl = entrega.getComprobanteUrl();
    }

    public void resolver(String resolucion, String motivo) {
        this.resolucion = resolucion;
        this.motivoResolucion = motivo;
        this.fechaResolucion = LocalDateTime.now();
    }
}
