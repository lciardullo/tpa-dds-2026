package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import ar.edu.utn.frba.domain.usuario.Usuario;

public class DonantePersonaJuridica extends Donante {

    private String razonSocial;
    private TipoAsociacion tipo;
    private String rubro;
    private Representante representante;

    public DonantePersonaJuridica(Usuario usuario, String razonSocial, TipoAsociacion tipo, String rubro, Representante representante) {
        super(usuario);
        this.razonSocial = razonSocial;
        this.tipo = tipo;
        this.rubro = rubro;
        this.representante = representante;
    }
}
