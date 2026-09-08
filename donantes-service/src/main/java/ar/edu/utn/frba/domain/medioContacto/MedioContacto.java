package ar.edu.utn.frba.domain.medioContacto;

import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "medio_contacto")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MedioContacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private TipoMedio tipo;
    private String valor;
    @Column(name = "es_preferido")
    private boolean preferido;

    public MedioContacto(TipoMedio tipo, String valor) {
        this.tipo = tipo;
        this.valor = valor;
    }
}
