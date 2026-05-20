package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import lombok.Getter;
import lombok.Setter;

@Setter
public abstract class Necesidad {
    @Getter
    private SubCategoria subcategoria;
    private String descripcion;
    private Double cantRequerida;
    @Getter
    private Double cantRecibida;

    public void registrarCantRecibida(BienDonado bienDonado) {
        this.cantRecibida += bienDonado.getCantidad().doubleValue();
    }

    public Boolean estaSatisfecha() {
        return this.cantRecibida >= this.cantRequerida;
    }
}
