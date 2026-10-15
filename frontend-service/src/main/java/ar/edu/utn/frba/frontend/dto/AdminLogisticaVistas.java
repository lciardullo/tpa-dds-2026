package ar.edu.utn.frba.frontend.dto;

import java.util.List;

// Modelos de vista (ya formateados) de las pantallas de logística del admin.
public final class AdminLogisticaVistas {

    private AdminLogisticaVistas() {
    }

    public record CamionFila(
            Long id,
            String patente,
            int volumen,
            int altura,
            int carga,
            String chofer,
            String ubicacion,
            String estado,
            String searchText,
            String identificadorGps) {
    }

    public record Parada(
            int numero,
            String entidad,
            String detalle,
            String estado,
            String chip,
            boolean hecha,
            boolean actual,
            Long entregaId,
            String estadoCodigo) {
        public boolean enTraslado() { return "EN_RUTA".equals(estadoCodigo); }
        public boolean puedeVolverAPendiente() {
            return "NO_RECIBIDA".equals(estadoCodigo) || "REPLANIFICABLE".equals(estadoCodigo);
        }
    }

    public record RutaTarjeta(
            Long id,
            String patente,
            String chofer,
            String inicio,
            int paradas,
            String estado,
            String chip,
            List<Parada> items,
            boolean puedeIniciar,
            boolean enCurso,
            boolean puedeFinalizar,
            Long choferId) {
    }

    public record Planificacion(int entregasPendientes, int camionesDisponibles) {
    }

    public record Kpis(
            String donaciones,
            String rutasActivas,
            String rutasDetalle,
            String camiones,
            String camionesDetalle,
            String fallidas) {
    }

    public record Actividad(String chip, String etiqueta, String texto) {
    }
}
