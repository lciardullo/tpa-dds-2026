package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "necesidad")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Necesidad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategoria_id", nullable = false)
    private SubCategoria subCategoria;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entidad_beneficiaria_id")
    private EntidadBeneficiaria entidadBeneficiaria;
    private String descripcion;
    private Double cantRequerida;
    private Double cantRecibida;

    protected Necesidad() {
    }

    public void asociarAEntidad(EntidadBeneficiaria entidadBeneficiaria) {
        this.entidadBeneficiaria = entidadBeneficiaria;
    }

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
