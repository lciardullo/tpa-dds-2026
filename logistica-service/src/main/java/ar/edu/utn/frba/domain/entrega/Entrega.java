package ar.edu.utn.frba.domain.entrega;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.EstadoEntrega;
import ar.edu.utn.frba.exceptions.BusinessException;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity("entregas")
@Getter
@Setter
@NoArgsConstructor
public class Entrega {
    @Id
    private Long id;
    private String idEntidadBeneficiaria;
    /** Identifica la donación original; se usa para consultar sus datos y notificar al donante. */
    private String idDonacion;
    /** Identifica el segmento de la donación; se usa para actualizar su estado en Donaciones. */
    private String idDonacionSegmentada;
    private Direccion direccion;
    private double pesoKg;
    private double volumenM3;
    private EstadoEntrega estado;
    private LocalDateTime fechaEntrega;
    private String motivoFallida;
    private boolean replanificable;
    @dev.morphia.annotations.Version
    private Long revision;
    private java.util.List<CambioEstadoDonacion> estadosPendientes = new java.util.ArrayList<>();
    private java.util.List<String> fotos = new java.util.ArrayList<>();
    private boolean fotosPublicas;
    private String comprobanteUrl;
    private boolean recepcionConfirmada;
    private java.util.List<RevisionRecepcion> revisiones = new java.util.ArrayList<>();

    public void confirmarRecepcion() {
        if (estado != EstadoEntrega.ENTREGADA)
            throw new BusinessException("Solo se puede confirmar la recepción de una entrega realizada");
        recepcionConfirmada = true;
    }

    public Entrega(Long id, String idEntidadBeneficiaria, String idDonacion, String idDonacionSegmentada,
                   Direccion direccion, double pesoKg, double volumenM3, EstadoEntrega estado,
                   LocalDateTime fechaEntrega, String motivoFallida, boolean replanificable) {
        this.id = id; this.idEntidadBeneficiaria = idEntidadBeneficiaria;
        this.idDonacion = idDonacion; this.idDonacionSegmentada = idDonacionSegmentada;
        this.direccion = direccion; this.pesoKg = pesoKg; this.volumenM3 = volumenM3;
        this.estado = estado; this.fechaEntrega = fechaEntrega;
        this.motivoFallida = motivoFallida; this.replanificable = replanificable;
    }

    public void registrarEstadoDonacion(String estadoDonacion) {
        registrarEstadoDonacion(estadoDonacion, null);
    }

    public void registrarEstadoDonacion(String estadoDonacion, String detalle) {
        if (idDonacionSegmentada == null || idDonacionSegmentada.isBlank())
            throw new BusinessException("La entrega no tiene una donación segmentada asociada");
        var cambio = new CambioEstadoDonacion(Long.valueOf(idDonacionSegmentada), estadoDonacion);
        cambio.setDetalleNotificacion(detalle);
        estadosPendientes.add(cambio);
    }

    public Entrega(Long id,
                   String idEntidadBeneficiaria,
                   String idDonacion,
                   Direccion direccion,
                   double pesoKg,
                   double volumenM3,
                   EstadoEntrega estado,
                   LocalDateTime fechaEntrega,
                   String motivoFallida,
                   boolean replanificable) {
        this(id, idEntidadBeneficiaria, idDonacion, null, direccion, pesoKg, volumenM3, estado,
                fechaEntrega, motivoFallida, replanificable);
    }

    public Entrega(Direccion direccion, double pesoKg, double volumenM3) {
        this.direccion = direccion;
        this.pesoKg = pesoKg;
        this.volumenM3 = volumenM3;
        this.estado = EstadoEntrega.PENDIENTE;
        this.replanificable = false;
    }

    public void marcarComoNoRecibida(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new BusinessException("El motivo de la entrega no recibida es obligatorio");
        }
        if (recepcionConfirmada || (estado != EstadoEntrega.EN_RUTA && estado != EstadoEntrega.ENTREGADA))
            throw new BusinessException("Solo se puede reclamar una entrega en ruta o entregada sin recepción confirmada");
        revisiones.add(new RevisionRecepcion(motivo.trim(), this));
        registrarEstadoDonacion("En Revisión", "La entidad reportó que no recibió la donación. Motivo: " + motivo.trim());
        this.estado = EstadoEntrega.EN_REVISION;
        this.motivoFallida = motivo;
        this.replanificable = false;
    }

    public void resolverRevision(EstadoEntrega destino, String motivo) {
        if (estado != EstadoEntrega.EN_REVISION) throw new BusinessException("La entrega debe estar en revisión");
        if (motivo == null || motivo.isBlank()) throw new BusinessException("Indicá el motivo de la resolución");
        String estadoDonacion = switch (destino) {
            case EN_DEPOSITO -> "En Depósito";
            case REPLANIFICABLE -> "Asignada";
            case ENTREGADA -> "Entregada";
            default -> throw new BusinessException("Resolución de revisión inválida");
        };
        registrarEstadoDonacion(estadoDonacion, "Resolución administrativa: " + motivo.trim());
        if (!revisiones.isEmpty()) revisiones.getLast().resolver(estadoDonacion, motivo.trim());
        estado = destino;
        recepcionConfirmada = destino == EstadoEntrega.ENTREGADA;
        replanificable = destino == EstadoEntrega.REPLANIFICABLE;
        if (destino != EstadoEntrega.ENTREGADA) fechaEntrega = null;
        else if (fechaEntrega == null) fechaEntrega = LocalDateTime.now();
    }

    public void volverAPendiente() {
        if (this.estado != EstadoEntrega.NO_RECIBIDA && this.estado != EstadoEntrega.REPLANIFICABLE) {
            throw new BusinessException("Solo una entrega no recibida o replanificable puede volver a pendiente");
        }

        this.estado = EstadoEntrega.PENDIENTE;
        this.fechaEntrega = null;
        this.motivoFallida = null;
        this.replanificable = false;
    }
}
