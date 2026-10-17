package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.RegistroForm;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/** Coordina el alta. Conserva el intento confirmado en esta sesión si Auth falla. */
@Service
@SessionScope
public class AltaDonanteAdminService {
    private final RegistroService registro;
    private final DonantesApiService donantes;
    private final AuthDonantesApiService auth;
    private RegistroForm perfilPendiente;
    private UUID solicitudId;
    private boolean resultadoPerfilIncierto;
    private boolean cuentaExistente;

    public AltaDonanteAdminService(RegistroService registro, DonantesApiService donantes, AuthDonantesApiService auth) {
        this.registro = registro; this.donantes = donantes; this.auth = auth;
    }
    public synchronized void registrar(RegistroForm form) {
        validar(form);
        String email = (form.esJuridica() ? form.jEmail() : form.email()).trim().toLowerCase(Locale.ROOT);
        if (resultadoPerfilIncierto) {
            throw new IllegalArgumentException("No se pudo confirmar el alta anterior. Revisá en Donantes si se guardó antes de iniciar otro registro. No vuelvas a enviarlo para evitar duplicados.");
        }
        if (perfilPendiente == null) {
            var personas = donantes.obtenerPersonas();
            if (!form.esJuridica() && personas.stream().anyMatch(p -> normalizarDni(p.dni()).equals(normalizarDni(form.dni())))) {
                throw new IllegalArgumentException("Ya existe un donante con ese DNI.");
            }
            boolean existePersona = personas.stream()
                    .anyMatch(p -> p.email() != null && email.equalsIgnoreCase(p.email().valor()));
            boolean existeJuridica = donantes.obtenerPersonasJuridicas().stream()
                    .anyMatch(p -> p.email() != null && email.equalsIgnoreCase(p.email().valor()));
            if (existePersona || existeJuridica) {
                throw new IllegalArgumentException("Ya existe un donante con ese email. Este formulario es para altas nuevas; no vuelvas a registrar el perfil existente.");
            }
            cuentaExistente = !auth.disponible(email);
            if (cuentaExistente) {
                try { auth.validarVinculo(email, form.password(), false); }
                catch (RuntimeException e) { throw new IllegalArgumentException("No se pudo vincular la cuenta. Usá la contraseña actual de una entidad que todavía no tenga perfil donante."); }
            }
            // Si el POST pierde su respuesta no repetimos una escritura cuyo resultado desconocemos.
            try {
                registro.registrarDonante(form);
            } catch (org.springframework.web.reactive.function.client.WebClientResponseException e) {
                if (e.getStatusCode().is5xxServerError()) resultadoPerfilIncierto = true;
                throw e;
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (RuntimeException e) {
                resultadoPerfilIncierto = true;
                throw new IllegalArgumentException("No pudimos confirmar si se guardó el donante. Revisá el servicio de Donantes antes de reintentar.");
            }
            perfilPendiente = form.sinCredenciales();
            solicitudId = UUID.randomUUID();
        } else if (!perfilPendiente.equals(form.sinCredenciales())) {
            throw new IllegalArgumentException("Hay un donante guardado cuya cuenta está pendiente. Reintentá con los mismos datos del perfil y la misma contraseña.");
        }
        String nombre = form.esJuridica() ? form.razonSocial() : form.nombre() + " " + form.apellido();
        try {
            auth.crear(solicitudId, nombre, email, form.password());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("El donante ya se guardó, pero no pudimos confirmar su cuenta. Mantené esta sesión e ingresá nuevamente la misma contraseña en ambos campos para reintentar. Si persiste, revisá Auth.");
        }
        try {
            if (!cuentaExistente) donantes.enviarBienvenida(email, form.password());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("La cuenta está creada, pero no pudimos confirmar su bienvenida. Reintentá con los mismos datos y contraseña para completar el envío sin duplicarla.");
        }
        perfilPendiente = null;
        solicitudId = null;
        cuentaExistente = false;
    }
    private void validar(RegistroForm f) {
        if (f == null || f.esBeneficiaria()) throw new IllegalArgumentException("Solo se admite el alta de donantes.");
        String email = f.esJuridica() ? f.jEmail() : f.email();
        if (email == null || !email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Ingresá un email válido para la cuenta.");
        if (!f.esJuridica() && !"EMAIL".equals(f.contactoPreferido()))
            throw new IllegalArgumentException("Para crear la cuenta, seleccioná Email como medio de contacto.");
        if (f.password() == null || f.password().length() < 12
                || f.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("La contraseña debe tener al menos 12 caracteres y como máximo 72 bytes UTF-8.");
        if (!f.password().equals(f.passwordConfirmacion()))
            throw new IllegalArgumentException("Las contraseñas no coinciden.");
    }

    private String normalizarDni(String valor) {
        return valor == null ? "" : valor.replaceAll("[.\\s]", "").replaceFirst("^0+(?!$)", "");
    }
}
