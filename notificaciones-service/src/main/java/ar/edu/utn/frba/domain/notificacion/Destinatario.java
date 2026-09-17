package ar.edu.utn.frba.domain.notificacion;

import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "destinatario")
@NoArgsConstructor
@Getter
@Setter
public class Destinatario{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "destinatario_id")
    private String id;

    @Column(name = "destinatario_externo_id", unique = true, nullable = false)
    private String idExterno;

    @Column
    private String nombre;

    public Destinatario(String idExterno, String nombre) {
        this.idExterno = idExterno;
        this.nombre = nombre;
    }
}
