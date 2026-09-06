package ar.edu.utn.frba.domain.chofer;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity("choferes")
@Getter
@Setter
@NoArgsConstructor
public class Chofer {

    @Id
    private Long id;
    private String nombre;
    private String apellido;
    private String dni;
    private String telefono;
    private boolean activo;

    public Chofer(String nombre, String apellido, String dni, String telefono) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.telefono = telefono;
        this.activo = true;
    }

    public void darDeBaja() {
        this.activo = false;
    }
}
