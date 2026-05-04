package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class DonantePersonaJuridica {

    private String razonSocial;
    private TipoAsociacion tipo;
    private Rubro rubro;

    private List<Representante> representantes = new ArrayList<>();

    public DonantePersonaJuridica(
            TipoAsociacion tipo,
            String razonSocial,
            Rubro rubro
    ) {
        this.tipo = tipo;
        this.razonSocial = razonSocial;
        this.rubro = rubro;
    }

    public void agregarRepresentante(Representante representante) {
        this.representantes.add(representante);
    }
}
