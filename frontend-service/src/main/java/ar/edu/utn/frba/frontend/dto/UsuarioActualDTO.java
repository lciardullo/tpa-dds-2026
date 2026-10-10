package ar.edu.utn.frba.frontend.dto;

import java.util.Map;

// Lo que necesitan las vistas del shell (sidebar y topbar) para mostrar quién está logueado.
// rutaBase es el prefijo de las rutas del rol: "/admin", "/donante" o "/beneficiaria".
// id es el id del donante (UUID) o de la entidad en donantes-service; null si no se pudo determinar.
public record UsuarioActualDTO(
        String nombre,
        String iniciales,
        String rol,
        String rolEtiqueta,
        String rutaBase,
        Map<String, String> datos,
        String insignia,
        int notificacionesSinLeer,
        String id) implements java.io.Serializable {   // se guarda en la sesión (PerfilSesion)
}
