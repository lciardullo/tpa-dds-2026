package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.internal.WebApiCallerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/** Alta pública de perfil y cuenta. Conserva el intento si Auth pierde su respuesta. */
@Service
@SessionScope
public class RegistroPublicoService {
    private final RegistroService formularios;
    private final WebApiCallerService api;
    private final String donantesUrl;
    private final String authUrl;
    private RegistroForm pendiente;
    private UUID solicitudId;
    private boolean perfilIncierto;

    public RegistroPublicoService(RegistroService formularios, WebApiCallerService api,
            @Value("${services.donantes.base-url}") String donantesUrl,
            @Value("${services.auth.base-url}") String authUrl) {
        this.formularios = formularios;
        this.api = api;
        this.donantesUrl = donantesUrl;
        this.authUrl = authUrl;
    }

    public List<RubroDTO> rubros() {
        return api.getListInterno(donantesUrl + "/api/v1/rubros", RubroDTO.class);
    }

    public synchronized void registrar(RegistroForm f) {
        if (!"donante".equals(f.rol()) || !List.of("fisica", "juridica").contains(f.tipoPersona() == null ? "" : f.tipoPersona()))
            throw new IllegalArgumentException("Elegí persona humana o persona jurídica para registrarte como donante.");
        String email = f.esJuridica() ? f.jEmail() : f.email();
        if (email == null || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Ingresá un email válido.");
        email = email.trim().toLowerCase(Locale.ROOT);
        if (!f.esJuridica() && !"EMAIL".equals(f.contactoPreferido()))
            throw new IllegalArgumentException("Seleccioná Email como medio de contacto.");
        if (f.password() == null || f.password().length() < 12 || f.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("La contraseña debe tener al menos 12 caracteres y como máximo 72 bytes UTF-8.");
        if (!f.password().equals(f.passwordConfirmacion()))
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
        Object perfil = f.esJuridica() ? formularios.juridica(f) : formularios.persona(f);
        if (perfilIncierto)
            throw new IllegalArgumentException("No pudimos confirmar el registro anterior. Contactá a administración antes de volver a registrarte para evitar duplicados.");
        if (pendiente != null && !pendiente.equals(f.sinCredenciales()))
            throw new IllegalArgumentException("Tu perfil ya se guardó. Reintentá con los mismos datos y la misma contraseña para completar la cuenta.");
        if (solicitudId == null) solicitudId = UUID.randomUUID();
        String nombre = f.esJuridica() ? f.razonSocial() : f.nombre() + " " + f.apellido();
        var cuenta = new AuthDonantesApiService.Solicitud(solicitudId, nombre, email, f.password());
        api.post(authUrl + "/api/auth/registro-donante/validar", cuenta, Void.class);
        if (pendiente == null) {
            var personas = api.getListInterno(donantesUrl + "/api/v1/donantes/personas", DonantePersonaDTO.class);
            var juridicas = api.getListInterno(donantesUrl + "/api/v1/donantes/personas-juridicas", DonantePersonaJuridicaDTO.class);
            String correo = email;
            if (personas.stream().anyMatch(p -> p.email() != null && correo.equalsIgnoreCase(p.email().valor()))
                    || juridicas.stream().anyMatch(p -> p.email() != null && correo.equalsIgnoreCase(p.email().valor()))
                    || (!f.esJuridica() && personas.stream().anyMatch(p -> normalizarDni(p.dni()).equals(normalizarDni(f.dni())))))
                throw new IllegalArgumentException("Ya hay un donante registrado con esos datos. Iniciá sesión o contactá a administración.");
            try {
                api.postInterno(donantesUrl + "/api/v1/donantes/" + (f.esJuridica() ? "personas-juridicas" : "personas"), perfil, Void.class);
            } catch (WebClientResponseException e) {
                perfilIncierto = e.getStatusCode().is5xxServerError();
                throw e;
            } catch (RuntimeException e) {
                perfilIncierto = true;
                throw new IllegalArgumentException("No pudimos confirmar si se guardó el perfil. Contactá a administración antes de reintentar.");
            }
            pendiente = f.sinCredenciales();
        }
        try {
            api.post(authUrl + "/api/auth/registro-donante", cuenta, Void.class);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Tu perfil ya se guardó, pero falta confirmar la cuenta. Mantené esta sesión y reintentá con los mismos datos y contraseña. Si persiste, contactá a administración.");
        }
        pendiente = null;
        solicitudId = null;
    }

    private String normalizarDni(String dni) {
        return dni == null ? "" : dni.replaceAll("[.\\s]", "").replaceFirst("^0+(?!$)", "");
    }
}
