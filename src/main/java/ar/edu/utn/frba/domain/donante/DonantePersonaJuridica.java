package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

//<<<<<<< HEAD
@Getter
public class DonantePersonaJuridica extends Donante {
//=======
public class DonantePersonaJuridica implements Donante {
//>>>>>>> origin/requerimiento-4

    private String razonSocial;
    private TipoAsociacion tipo;
    private String rubro;
    private Usuario usuario;
//<<<<<<< HEAD
//=======
    private List<MedioContacto> mediosContacto;
    private Representante representante;
    private TipoDonante tipoDonante;
//>>>>>>> origin/requerimiento-4

    private List<MedioContacto> mediosContacto = new ArrayList<>();
    private List<Representante> representantes = new ArrayList<>();

    public DonantePersonaJuridica(
            TipoAsociacion tipo,
            String razonSocial,
            String rubro,
            Usuario usuario,
            MedioContacto medioPreferido
    ) {
        super(ar.edu.utn.frba.domain.enumeracion.TipoDonante.JURIDICA, medioPreferido);
        this.tipo = tipo;
        this.razonSocial = razonSocial;
        this.rubro = rubro;
        this.usuario = usuario;
    }

    public void agregarMedioContacto(MedioContacto medio) {
        this.mediosContacto.add(medio);
    }

    public void agregarRepresentante(Representante representante) {
        this.representantes.add(representante);
    }
}