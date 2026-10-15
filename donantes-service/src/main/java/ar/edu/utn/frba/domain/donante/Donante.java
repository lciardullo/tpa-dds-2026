package ar.edu.utn.frba.domain.donante;

import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.usuario.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

    private String nombre;
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_donante", nullable = false)
    private TipoDonante tipoDonante;
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "donante_id")
    private List<MedioContacto> mediosContacto = new ArrayList<>();

    @Transient
    private Usuario usuario;
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "direccion_id")
    private Direccion direccion;
    private Date UltimaInteraccion;
    private Date interaccionConAvisoInactividad;
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean bienvenidaNotificada;

    public Donante(String nombre, MedioContacto email, TipoDonante tipoDonante) {
        if (email == null || email.getTipo() != TipoMedio.EMAIL) {
            throw new IllegalArgumentException("El donante debe tener un email obligatorio");
        }
        if (tipoDonante == null) {
            throw new IllegalArgumentException("El tipo de donante es obligatorio");
        }
        this.nombre = nombre;
        this.tipoDonante = tipoDonante;
        this.mediosContacto.add(email);
        email.setPreferido(true);
        this.UltimaInteraccion = new Date();
    }

    public Donante(String nombre, MedioContacto email) {
        this(nombre, email, TipoDonante.PERSONA);
    }

    public static Donante referencia(UUID id) {
        Donante donante = new Donante();
        donante.id = id;
        return donante;
    }

    public MedioContacto getMedioPreferido() {
        return mediosContacto.stream()
                .filter(MedioContacto::isPreferido)
                .findFirst()
                .orElse(null);
    }

    public void elegirMedioPreferido(MedioContacto medio) {
        if (medio == null) {
            throw new IllegalArgumentException("El medio de contacto preferido es obligatorio");
        }

        mediosContacto.forEach(contacto -> contacto.setPreferido(false));
        MedioContacto medioRegistrado = mediosContacto.stream()
                .filter(contacto -> contacto.getTipo() == medio.getTipo()
                        && contacto.getValor().equals(medio.getValor()))
                .findFirst()
                .orElseGet(() -> {
                    mediosContacto.add(medio);
                    return medio;
                });
        medioRegistrado.setPreferido(true);
    }

    public void agregarMedioContacto(MedioContacto medio) {
        this.mediosContacto.add(medio);
    }
}
