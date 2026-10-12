package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.*;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@SessionScope
public class AltaEntidadAdminService {
    private final DonantesApiService donantes;
    private final AuthDonantesApiService auth;
    private AltaEntidadForm pendiente;
    private UUID solicitudId;
    private boolean resultadoIncierto;

    public AltaEntidadAdminService(DonantesApiService donantes, AuthDonantesApiService auth) {
        this.donantes = donantes;
        this.auth = auth;
    }

    public synchronized void registrar(AltaEntidadForm f) {
        validar(f);
        String email = f.email().trim().toLowerCase(Locale.ROOT);
        if (resultadoIncierto) throw new IllegalArgumentException(
                "No pudimos confirmar si se guardó la entidad anterior. Revisá los registros antes de volver a enviarla para evitar duplicados.");
        if (pendiente == null) {
            if (!auth.disponible(email)) throw new IllegalArgumentException("Ese email ya tiene una cuenta de acceso.");
            boolean existe = donantes.obtenerEntidadesBeneficiarias().stream().anyMatch(e ->
                    e.mails() != null && e.mails().stream().anyMatch(m -> email.equalsIgnoreCase(m.valor())));
            existe |= donantes.obtenerPersonas().stream().anyMatch(p -> p.email() != null && email.equalsIgnoreCase(p.email().valor()));
            existe |= donantes.obtenerPersonasJuridicas().stream().anyMatch(p -> p.email() != null && email.equalsIgnoreCase(p.email().valor()));
            if (existe) throw new IllegalArgumentException("Ya existe un perfil con ese email. Usá otro para una entidad nueva.");
            try {
                donantes.crearEntidadBeneficiaria(new EntidadBeneficiariaCreateDTO(f.razonSocial().trim(),
                        new DireccionDTO(f.calle().trim(), f.numero().trim(), f.ciudad().trim(), f.provincia().trim()),
                        new EntidadBeneficiariaCreateDTO.ValorDTO(f.telefono().trim()),
                        List.of(new EntidadBeneficiariaCreateDTO.ValorDTO(email))));
            } catch (WebClientResponseException e) {
                if (e.getStatusCode().is5xxServerError()) resultadoIncierto = true;
                throw e;
            } catch (RuntimeException e) {
                resultadoIncierto = true;
                throw new IllegalArgumentException("No pudimos confirmar si se guardó la entidad. Revisá los registros antes de reintentar.");
            }
            pendiente = f.sinCredenciales();
            solicitudId = UUID.randomUUID();
        } else if (!pendiente.equals(f.sinCredenciales())) {
            throw new IllegalArgumentException("La entidad ya se guardó y su cuenta está pendiente. Reintentá con los mismos datos y contraseña.");
        }
        try {
            auth.crearEntidad(solicitudId, f.razonSocial().trim(), email, f.password());
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("La entidad se guardó, pero no pudimos confirmar su cuenta. Mantené esta sesión y reintentá con los mismos datos y la misma contraseña.");
        }
        pendiente = null;
        solicitudId = null;
    }

    private void validar(AltaEntidadForm f) {
        if (f == null) throw new IllegalArgumentException("Completá los datos de la entidad.");
        exigir(f.razonSocial(), "razón social"); exigir(f.telefono(), "teléfono");
        exigir(f.calle(), "calle"); exigir(f.numero(), "número");
        exigir(f.ciudad(), "ciudad"); exigir(f.provincia(), "provincia");
        if (f.email() == null || !f.email().trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Ingresá un email válido para la entidad.");
        if (f.password() == null || f.password().length() < 12 || f.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("La contraseña debe tener al menos 12 caracteres y como máximo 72 bytes UTF-8.");
        if (!f.password().equals(f.passwordConfirmacion())) throw new IllegalArgumentException("Las contraseñas no coinciden.");
    }
    private void exigir(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Falta completar: " + campo + ".");
    }
}
