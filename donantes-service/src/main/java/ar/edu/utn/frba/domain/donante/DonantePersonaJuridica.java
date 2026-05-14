package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class DonantePersonaJuridica {

    private String razonSocial;
    private TipoAsociacion tipo;
    private Rubro rubro;
    private Donante donante;

    private List<Representante> representantes = new ArrayList<>();

    public DonantePersonaJuridica(
            TipoAsociacion tipo,
            String razonSocial
    ) {
        this.tipo = tipo;
        this.razonSocial = razonSocial;
    }

    public void agregarRepresentante(Representante representante) {
        this.representantes.add(representante);
    }
}
