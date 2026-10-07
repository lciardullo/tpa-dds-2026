package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.DonantePersonaDTO;
import ar.edu.utn.frba.frontend.dto.DonantePersonaJuridicaDTO;
import ar.edu.utn.frba.frontend.dto.EntidadBeneficiariaDTO;
import ar.edu.utn.frba.frontend.dto.MetricasDTO;
import ar.edu.utn.frba.frontend.dto.UsuarioActualDTO;
import ar.edu.utn.frba.frontend.services.internal.Intento;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

// Simula quién es el donante / la entidad logueada hasta que exista el login (auth-service).
// Toma una persona o entidad real de donantes-service, así las pantallas muestran datos que existen:
// la que indiquen simulacion.donante-id / simulacion.entidad-id en application.yaml, o la primera que haya.
// Si donantes-service no responde, usa datos fijos de ejemplo (sin id, entonces las listas salen vacías).
// TODO: reemplazar por el usuario de la sesión cuando haya login.
@Service
public class UsuarioSimuladoService {

    private static final long VIGENCIA_MS = 30_000;

    private final DonantesApiService donantes;
    private final IncentivosApiService incentivos;
    private final NotificacionesVistaService notificaciones;
    private final String donanteIdConfigurado;
    private final String entidadIdConfigurada;

    private volatile Cache<UsuarioActualDTO> cacheDonante;
    private volatile Cache<UsuarioActualDTO> cacheEntidad;

    public UsuarioSimuladoService(
            DonantesApiService donantes,
            IncentivosApiService incentivos,
            NotificacionesVistaService notificaciones,
            @Value("${simulacion.donante-id:}") String donanteIdConfigurado,
            @Value("${simulacion.entidad-id:}") String entidadIdConfigurada) {
        this.donantes = donantes;
        this.incentivos = incentivos;
        this.notificaciones = notificaciones;
        this.donanteIdConfigurado = donanteIdConfigurado;
        this.entidadIdConfigurada = entidadIdConfigurada;
    }

    private record Cache<T>(T valor, long momento) {
        boolean vigente() {
            return System.currentTimeMillis() - momento < VIGENCIA_MS;
        }
    }

    public UsuarioActualDTO donante() {
        Cache<UsuarioActualDTO> actual = cacheDonante;
        if (actual == null || !actual.vigente()) {
            actual = new Cache<>(armarDonante(), System.currentTimeMillis());
            cacheDonante = actual;
        }
        return actual.valor();
    }

    public UsuarioActualDTO beneficiaria() {
        Cache<UsuarioActualDTO> actual = cacheEntidad;
        if (actual == null || !actual.vigente()) {
            actual = new Cache<>(armarEntidad(), System.currentTimeMillis());
            cacheEntidad = actual;
        }
        return actual.valor();
    }

    private UsuarioActualDTO armarDonante() {
        List<DonantePersonaDTO> personas = Intento.de("personas", donantes::obtenerPersonas, List.<DonantePersonaDTO>of());
        List<DonantePersonaJuridicaDTO> juridicas = Intento.de("personas jurídicas", donantes::obtenerPersonasJuridicas,
                List.<DonantePersonaJuridicaDTO>of());

        UUID id;
        String nombre;
        Map<String, String> datos = new LinkedHashMap<>();
        boolean hayConfigurado = !donanteIdConfigurado.isBlank();
        DonantePersonaDTO persona = personas.stream()
                .filter(p -> !hayConfigurado || donanteIdConfigurado.equals(String.valueOf(p.id())))
                .findFirst().orElse(null);
        DonantePersonaJuridicaDTO juridica = persona != null ? null : juridicas.stream()
                .filter(j -> !hayConfigurado || donanteIdConfigurado.equals(String.valueOf(j.id())))
                .findFirst().orElse(null);

        if (persona != null) {
            id = persona.id();
            nombre = persona.nombre() + " " + persona.apellido();
            if (persona.email() != null) datos.put("Email", persona.email().valor());
            datos.put("Documento", "DNI " + persona.dni());
        } else if (juridica != null) {
            id = juridica.id();
            nombre = juridica.razonSocial();
            if (juridica.email() != null) datos.put("Email", juridica.email().valor());
        } else {
            return fijoDonante();
        }

        String idTexto = id != null ? id.toString() : null;
        String insignia = id == null ? null : Intento.de("métricas", () -> etiquetaCategoria(incentivos.obtenerMetricas(id)), null);
        return new UsuarioActualDTO(nombre, iniciales(nombre), "DONANTE", "Persona donante", "/donante",
                datos, insignia, notificaciones.sinLeer(idTexto), idTexto);
    }

    private UsuarioActualDTO armarEntidad() {
        List<EntidadBeneficiariaDTO> entidades = Intento.de("entidades", donantes::obtenerEntidadesBeneficiarias,
                List.<EntidadBeneficiariaDTO>of());
        EntidadBeneficiariaDTO entidad = entidades.stream()
                .filter(e -> entidadIdConfigurada.isBlank() || entidadIdConfigurada.equals(String.valueOf(e.id())))
                .findFirst().orElse(null);
        if (entidad == null) {
            return fijoEntidad();
        }
        Map<String, String> datos = new LinkedHashMap<>();
        if (entidad.mails() != null && !entidad.mails().isEmpty()) datos.put("Email", entidad.mails().get(0).valor());
        if (entidad.telefono() != null) datos.put("Teléfono", entidad.telefono().valor());
        String idTexto = String.valueOf(entidad.id());
        return new UsuarioActualDTO(entidad.razonSocial(), iniciales(entidad.razonSocial()), "BENEFICIARIA",
                "Entidad beneficiaria", "/beneficiaria", datos, null, notificaciones.sinLeer(idTexto), idTexto);
    }

    private UsuarioActualDTO fijoDonante() {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("Email", "ana@correo.com");
        datos.put("Documento", "DNI 12345678");
        return new UsuarioActualDTO("Ana Pérez", "AP", "DONANTE", "Persona donante", "/donante", datos, null, 0, null);
    }

    private UsuarioActualDTO fijoEntidad() {
        Map<String, String> datos = new LinkedHashMap<>();
        datos.put("Email", "contacto@hogaresperanza.org");
        datos.put("Representante", "María Sánchez");
        return new UsuarioActualDTO("Hogar de Niños Esperanza", "HN", "BENEFICIARIA", "Entidad beneficiaria",
                "/beneficiaria", datos, null, 0, null);
    }

    public static String etiquetaCategoria(MetricasDTO metricas) {
        if (metricas == null || metricas.categoriaActual() == null) return null;
        return switch (metricas.categoriaActual()) {
            case "COLABORADOR" -> "Colaborador";
            case "SOSTENEDOR" -> "Sostenedor";
            case "TRANSFORMADOR" -> "Transformador";
            default -> metricas.categoriaActual();
        };
    }

    private String iniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) return "?";
        String[] partes = nombre.trim().split("\\s+");
        String primera = partes[0].substring(0, 1);
        String segunda = partes.length > 1 ? partes[1].substring(0, 1) : "";
        return (primera + segunda).toUpperCase();
    }
}
