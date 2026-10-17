package ar.edu.utn.frba.frontend.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Nombres de rol tal como los emite el auth-service en el claim "roles" (sin prefijo ROLE_).
// ADMIN y DONANTE están confirmados en el auth-service; el de la entidad beneficiaria todavía no.
// TODO: confirmar con el equipo el nombre real del rol de entidad beneficiaria (hoy: ENTIDAD).
@ConfigurationProperties(prefix = "seguridad")
public record RolesProperties(String rolEntidad) {

    public static final String ADMIN = "ADMIN";
    public static final String DONANTE = "DONANTE";

    public RolesProperties {
        if (rolEntidad == null || rolEntidad.isBlank()) {
            rolEntidad = "ENTIDAD";
        }
    }
}
