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
    private Long entidadId;
    private UUID solicitudId;
    private boolean cuentaConfirmada;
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
            boolean existe = donantes.obtenerEntidadesBeneficiarias().stream().anyMatch(e ->
                    e.mails() != null && e.mails().stream().anyMatch(m -> email.equalsIgnoreCase(m.valor())));
            if (existe) throw new IllegalArgumentException("Ya existe una entidad con ese email.");
            if (!auth.disponible(email)) {
                try { auth.validarVinculo(email, f.password(), true); }
                catch (RuntimeException e) { throw new IllegalArgumentException("No se pudo vincular la cuenta. Usá la contraseña actual de una cuenta donante que todavía no tenga perfil de entidad."); }
            }
            try {
                var creada = donantes.crearEntidadBeneficiaria(new EntidadBeneficiariaCreateDTO(f.razonSocial().trim(),
                        new DireccionDTO(f.calle().trim(), f.numero().trim(), f.ciudad().trim(), f.provincia().trim()),
                        new EntidadBeneficiariaCreateDTO.ValorDTO(f.telefono().trim()),
                        List.of(new EntidadBeneficiariaCreateDTO.ValorDTO(email))));
                if (creada == null || creada.id() == null) throw new IllegalStateException("El alta no devolvió el ID de la entidad");
                entidadId = creada.id();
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
            throw new IllegalArgumentException("El alta anterior está pendiente. Reintentá con los mismos datos y contraseña.");
        }
        if (!cuentaConfirmada) {
            try {
                auth.crearEntidad(solicitudId, f.razonSocial().trim(), email, f.password());
                cuentaConfirmada = true;
            } catch (RuntimeException e) {
                throw new IllegalArgumentException("La entidad se guardó, pero no pudimos confirmar su cuenta. Mantené esta sesión y reintentá con los mismos datos y la misma contraseña.");
            }
        }
        try {
            donantes.enviarBienvenidaEntidad(entidadId, email);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("La cuenta está lista, pero no pudimos confirmar que se programó el correo de bienvenida. Mantené esta sesión y reintentá el alta con los mismos datos.");
        }
        pendiente = null;
        entidadId = null;
        solicitudId = null;
        cuentaConfirmada = false;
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
