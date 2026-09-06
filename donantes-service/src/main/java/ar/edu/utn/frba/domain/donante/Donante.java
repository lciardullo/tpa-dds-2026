package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "donante")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Donante {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "medio_preferido_id")
    private MedioContacto medioPreferido;
    private String nombre;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_id")
    private List<MedioContacto> mediosContacto = new ArrayList<>();

    @Transient
    private Usuario usuario;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "direccion_id")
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

    public static Donante referencia(UUID id) {
        Donante donante = new Donante();
        donante.id = id;
        return donante;
    }

    public void elegirMedioPreferido(MedioContacto tipoMedio) {
        this.medioPreferido = tipoMedio;
    }

    public void agregarMedioContacto(MedioContacto medio) {
        this.mediosContacto.add(medio);
    }
}
