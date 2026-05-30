package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public abstract class Necesidad {
    private Long id;
    private SubCategoria subCategoria;
    private String descripcion;
    private Double cantRequerida;
    private Double cantRecibida;

    protected Necesidad(SubCategoria subCategoria,
                        String descripcion,
                        Double cantRequerida) {

        this.subCategoria = subCategoria;
        this.descripcion = descripcion;
        this.cantRequerida = cantRequerida;
        this.cantRecibida = 0.0;
    }

    public void registrarCantRecibida(BienDonado bienDonado) {
        this.cantRecibida += bienDonado.getCantidad().doubleValue();
    }

    public Boolean estaSatisfecha() {
        return this.cantRecibida >= this.cantRequerida;
    }
}
