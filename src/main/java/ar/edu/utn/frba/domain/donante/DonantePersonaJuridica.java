package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;

import java.util.List;

public class DonantePersonaJuridica {

    private String razonSocial;
    private TipoAsociacion tipo;
    private String rubro;
    private Usuario usuario;
    private List<MedioContacto> mediosContacto;
    private Representante representante;

    public DonantePersonaJuridica(String razonSocial, TipoAsociacion tipo, String rubro, Usuario usuario, List<MedioContacto> mediosContacto, Representante representante) {
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.rubro = rubro;
        this.usuario = usuario;
        this.mediosContacto = mediosContacto;
        this.representante = representante;
    }
}
