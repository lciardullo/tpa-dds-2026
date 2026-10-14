package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.TipoAsociacion;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "donante_persona_juridica")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DonantePersonaJuridica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String razonSocial;
    private String numeroDocumento;
    @Enumerated(EnumType.STRING)
    private TipoAsociacion tipo;
    @ManyToOne
    @JoinColumn(name = "rubro_id")
    private Rubro rubro;
    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "donante_id", nullable = false, unique = true)
    private Donante donante;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_juridico_id")
    private List<Representante> representantes = new ArrayList<>();

    public DonantePersonaJuridica(
            TipoAsociacion tipo,
            String razonSocial
    ) {
        this.tipo = tipo;
        this.razonSocial = razonSocial;
    }

    public void agregarRepresentante(Representante representante) {
        this.representantes.add(representante);
    }
}
