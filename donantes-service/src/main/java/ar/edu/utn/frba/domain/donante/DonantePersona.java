package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.enumeracion.Genero;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@Entity
@Table(name = "donante_persona")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DonantePersona {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nombre;
    private String apellido;
    private Date edad;
    @jakarta.persistence.Column(nullable = false, unique = true)
    private String numeroDocumento;
    @Enumerated(EnumType.STRING)
    private Genero genero;
    @OneToOne(cascade = CascadeType.ALL, optional = false)
    @JoinColumn(name = "donante_id", nullable = false, unique = true)
    private Donante donante;

    public DonantePersona(
            String nombre,
            String apellido,
            Date edad,
            String numeroDocumento,
            Genero genero
    ) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        setNumeroDocumento(numeroDocumento);
        this.genero = genero;
    }

    public static String normalizarDni(String valor) {
        String dni = valor == null ? "" : valor.replace(".", "").replaceAll("\\s", "");
        if (!dni.matches("[0-9]+")) throw new IllegalArgumentException("El DNI debe contener solamente números.");
        return dni.replaceFirst("^0+(?!$)", "");
    }

    public void setNumeroDocumento(String valor) {
        this.numeroDocumento = normalizarDni(valor);
    }
}
