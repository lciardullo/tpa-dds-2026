package ar.edu.utn.frba.domain.medioContacto;

import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Embeddable
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
@NoArgsConstructor
public class MedioContacto {

    @Enumerated(value= EnumType.STRING)
    @Column(name = "medio_contacto_tipo", nullable = false)
    private TipoMedio tipo;

    @Column(name = "medio_contacto_valor", nullable = false)
    private String valor;

    public MedioContacto(TipoMedio tipo, String valor) {
        this.tipo = tipo;
        this.valor = valor;
    }
}
