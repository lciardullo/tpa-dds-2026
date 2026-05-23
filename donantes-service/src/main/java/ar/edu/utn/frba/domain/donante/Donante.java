package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class Donante {

    private Long id;

    private MedioContacto medioPreferido;
    private String nombre;
    private List<MedioContacto> mediosContacto = new ArrayList<>();

    private Usuario usuario;
    private Direccion direccion;
    private Date UltimaInteraccion;

    public Donante(String nombre ,MedioContacto email) {
        if (email == null || email.getTipo() != TipoMedio.EMAIL) {
            throw new IllegalArgumentException("El donante debe tener un email obligatorio");
        }
        this.nombre = nombre;
        this.mediosContacto.add(email);
        this.medioPreferido = email;
        this.UltimaInteraccion = new Date();
    }

    public void elegirMedioPreferido(MedioContacto tipoMedio) {
        this.medioPreferido = tipoMedio;
    }

    public void agregarMedioContacto(MedioContacto medio) {
        this.mediosContacto.add(medio);
    }

    public void cambiarDireccion(Direccion nuevaDireccion) {
        this.direccion = nuevaDireccion;
    }
}
