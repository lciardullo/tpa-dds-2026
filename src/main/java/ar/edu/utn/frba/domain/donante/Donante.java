package ar.edu.utn.frba.domain.donante;

//<<<<<<< HEAD
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public abstract class Donante {

    private String id;
    private TipoDonante tipoDonante;
    private MedioContacto medioPreferido;

    protected Donante(TipoDonante tipoDonante, MedioContacto medioPreferido) {
        this.tipoDonante = tipoDonante;
        this.medioPreferido = medioPreferido;
    }

    public void cambiarMedioPreferido(MedioContacto nuevoMedio) {
        this.medioPreferido = nuevoMedio;
    }
}
//=======
public interface Donante {

}
//>>>>>>> origin/requerimiento-4
