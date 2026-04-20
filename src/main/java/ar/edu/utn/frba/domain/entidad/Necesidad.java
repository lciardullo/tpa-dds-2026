package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import lombok.Setter;

@Setter
public abstract class Necesidad {
    private SubCategoria subcategoria;
    private String descripcion;
    private Integer cantRequerida;
    private Integer cantRecibida;

    public void registrarCantRecibida(Integer cantidad) {
        this.cantRecibida += cantidad;
    }

    public Boolean estaSatisfecha() {
        return this.cantRecibida >= this.cantRequerida;
    }
}
