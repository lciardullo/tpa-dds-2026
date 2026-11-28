package ar.edu.utn.frba.frontend.dto;

import java.util.List;

// Modelos de vista (ya formateados) de las pantallas del donante y de la entidad beneficiaria.
public final class PortalVistas {

    private PortalVistas() {
    }

    public record RecepcionPendiente(Long rutaId, Long entregaId, String detalle, String donante,
                                     String patente, String chofer, boolean entregada) { }

    // Camión que está llevando una donación (ruta en curso, entrega en estado EN_RUTA).
    public record EnCamino(
            Long rutaId,
            Long entregaId,
            String patente,
            String chofer,
            String detalle,
            String entidad,
            String donante,
            String actualizacion,
            Double lat,
            Double lng) {
    }

    // Pin del mapa del donante / de la entidad.
    public record CamionPin(double lat, double lng, String patente, String actualizacion) {
    }

    public record DonanteResumen(
            String categoria,
            String donaciones,
            String enCamino,
            String entidadesAyudadas,
            String posicion) {
    }

    public record MisionVista(
            String nombre,
            String descripcion,
            String estado,        // "completa" | "progreso" | "bloqueada" | "perdida"
            String progreso,      // "32 / 50"
            int porcentaje,
            int restante) {
    }

    public record PasoCategoria(String nombre, String estado) {   // estado: "done" | "current" | "pending"
    }

    public record PuestoVista(int posicion, String nombre, int misiones, boolean yo) {
    }

    public record EntidadVista(String nombre, String detalle) {
    }

    public record NecesidadVista(Long id, String descripcion, String subcategoria, String cantidad, String tipo, boolean recurrente,
            String recibida, String pendiente, double cobertura, String estado, String periodo, String entidad) {
        public static NecesidadVista de(NecesidadDTO n, boolean recurrente, String entidad) {
            String tipo = recurrente ? "Recurrente · " + n.frecuencia().toLowerCase(java.util.Locale.ROOT) : "Extraordinaria";
            String periodo = n.inicioPeriodo() == null ? "" : "Desde " + n.inicioPeriodo() + " · Renueva " + n.proximaRenovacion();
            return new NecesidadVista(n.id(), n.descripcion(), n.subCategoria() == null ? "—" : n.subCategoria().nombre(),
                    numero(n.cantRequerida()), tipo, recurrente, numero(n.cantRecibida()), numero(n.cantPendiente()),
                    n.porcentajeCubierto() == null ? 0 : n.porcentajeCubierto(),
                    Boolean.TRUE.equals(n.satisfecha()) ? "Satisfecha" : "Abierta", periodo, entidad);
        }
        private static String numero(Double valor) {
            return valor == null ? "—" : java.math.BigDecimal.valueOf(valor).stripTrailingZeros().toPlainString();
        }
    }

    public record DonacionAsignadaFila(
            String descripcion,
            String donante,
            String categoria,
            String cantidad,
            String estado,
            String estadoFiltro,   // el estado sin la fecha ("Entregada · 02/08" -> "Entregada"), para el filtro de la tabla
            String chip,
            String searchText,
            String fotoUrl,
            Long idSegmentada) {
        public DonacionAsignadaFila(String descripcion, String donante, String categoria, String cantidad, String estado,
                String estadoFiltro, String chip, String searchText) {
            this(descripcion, donante, categoria, cantidad, estado, estadoFiltro, chip, searchText, null, null);
        }
    }

    public record IncentivosVista(
            String categoria,
            List<PasoCategoria> pasos,
            List<MisionVista> misiones,
            List<InsigniaDTO> insignias,
            String tituloRanking,
            List<PuestoVista> ranking, List<MesDonaciones> historial, boolean historialDisponible) {
    }

    public record MesDonaciones(String mes, long cantidad, double altura) {}
}
