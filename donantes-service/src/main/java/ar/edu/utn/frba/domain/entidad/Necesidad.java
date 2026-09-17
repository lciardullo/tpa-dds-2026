package ar.edu.utn.frba.domain.entidad;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "necesidad")
public class Necesidad {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "tipo_necesidad", nullable = false, length = 20)
    private String tipoNecesidad;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategoria_id", nullable = false)
    private SubCategoria subCategoria;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "entidad_beneficiaria_id")
    private EntidadBeneficiaria entidadBeneficiaria;
    private String descripcion;
    private Double cantRequerida;
    private Double cantRecibida;
    @Enumerated(EnumType.STRING)
    private Frecuencia frecuencia;

    protected Necesidad() {
    }

    public void asociarAEntidad(EntidadBeneficiaria entidadBeneficiaria) {
        this.entidadBeneficiaria = entidadBeneficiaria;
    }

    public Necesidad(TipoNecesidad tipoNecesidad,
                        SubCategoria subCategoria,
                        String descripcion,
                        Double cantRequerida,
                        Frecuencia frecuencia) {

        this.tipoNecesidad = tipoNecesidad.name();
        this.subCategoria = subCategoria;
        this.descripcion = descripcion;
        this.cantRequerida = cantRequerida;
        this.cantRecibida = 0.0;
        this.frecuencia = frecuencia;
    }

    public void registrarCantRecibida(BienDonado bienDonado) {
        this.cantRecibida += bienDonado.getCantidad().doubleValue();
    }

    public Boolean estaSatisfecha() {
        return this.cantRecibida >= this.cantRequerida;
    }

    public void reiniciarCiclo() {
        if (getTipoNecesidad() != TipoNecesidad.RECURRENTE) {
            throw new IllegalStateException("Solo las necesidades recurrentes pueden reiniciar su ciclo");
        }
        this.cantRecibida = 0.0;
    }

    public TipoNecesidad getTipoNecesidad() {
        return TipoNecesidad.valueOf(tipoNecesidad);
    }
}
