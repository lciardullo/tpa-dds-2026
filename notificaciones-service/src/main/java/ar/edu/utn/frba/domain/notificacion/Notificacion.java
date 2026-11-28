package ar.edu.utn.frba.domain.notificacion;

import jakarta.persistence.*;
import java.util.Date;

import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@org.hibernate.annotations.DynamicUpdate
@Table(name = "notificacion", indexes = {
        @Index(name = "idx_notificacion_envio", columnList = "estado_envio,proximo_intento"),
        @Index(name = "idx_notificacion_historial", columnList = "destinatario_id,fecha_creacion,id"),
        @Index(name = "idx_notificacion_sin_leer", columnList = "destinatario_id,leida")
})
@NoArgsConstructor
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinatario_id", nullable = false)
    private Destinatario destinatario;

    @Embedded
    private MedioContacto medio;

    @Column(columnDefinition = "TEXT")
    private String mensaje;

    @Column(name = "fecha_creacion", nullable = false)
    private Date fechaCreacion;

    @Column(name = "fecha_leida")
    private Date fechaHoraLeida;

    @Column(nullable = false)
    private Boolean leida;

    @Column(unique = true, length = 128)
    private String eventoId;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(length = 128)
    private String traceParent;
    private String estadoEnvio;
    private int intentosEnvio;
    private java.time.Instant proximoIntento;
    private java.time.Instant enviadaEn;
    private String ultimoErrorEnvio;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(columnDefinition = "TEXT")
    private String credencialesCifradas;

    public Notificacion(
        Destinatario destinatario,
        String mensaje,
        MedioContacto medio
    ) {
        this.id = id;
        this.destinatario = destinatario;
        this.medio = medio;
        this.mensaje = mensaje;
        this.fechaCreacion = new Date();
        this.fechaHoraLeida = null;
        this.leida = false;
        this.estadoEnvio = "PENDIENTE";
        this.proximoIntento = java.time.Instant.now();
    }

    public void marcarComoLeida() {
        this.leida = true;
    }
}
