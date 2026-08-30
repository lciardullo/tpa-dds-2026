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
@Table(name = "notificacion")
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
    }

    public void marcarComoLeida() {
        this.leida = true;
    }
}
