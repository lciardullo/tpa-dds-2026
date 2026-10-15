package ar.edu.utn.frba.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "usuarios")
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    // Identifica un alta desde el frontend para poder reintentar una respuesta perdida.
    @jakarta.persistence.Column(unique = true)
    private UUID solicitudAltaId;

    @JsonIgnore
    @jakarta.persistence.ElementCollection(fetch = FetchType.EAGER)
    @jakarta.persistence.CollectionTable(name = "usuario_altas_rol", joinColumns = @JoinColumn(name = "usuario_id"))
    @jakarta.persistence.MapKeyColumn(name = "rol")
    @jakarta.persistence.Column(name = "solicitud_id")
    private java.util.Map<String, UUID> solicitudesAltaRol = new java.util.HashMap<>();

    public java.util.Map<String, UUID> getSolicitudesAltaRol() { return solicitudesAltaRol; }

    public UUID getSolicitudAltaId() { return solicitudAltaId; }
    public void setSolicitudAltaId(UUID id) { solicitudAltaId = id; }

    private String nombre;
    private String fotoUrl;
    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }
    @jakarta.persistence.Column(nullable = false, unique = true)
    private String nombreDeUsuario;
    @JsonIgnore
    @jakarta.persistence.Column(nullable = false)
    private String contrasenia;
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "usuarios_roles", joinColumns = @JoinColumn(name = "usuario_id"), inverseJoinColumns = @JoinColumn(name = "rol_id"))
    private List<Rol> roles = new ArrayList<>();

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getNombreDeUsuario() { return nombreDeUsuario; }
    public void setNombreDeUsuario(String nombreDeUsuario) { this.nombreDeUsuario = nombreDeUsuario; }
    public String getContrasenia() { return contrasenia; }
    public void setContrasenia(String contrasenia) { this.contrasenia = contrasenia; }
    public List<Rol> getRoles() { return roles; }
    public void agregarRol(Rol rol) { roles.add(rol); }
}
