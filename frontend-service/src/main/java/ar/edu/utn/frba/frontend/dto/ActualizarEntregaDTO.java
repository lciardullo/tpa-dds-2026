package ar.edu.utn.frba.frontend.dto;

// Body de PATCH /api/v1/rutas/{rutaId}/entregas/{entregaId} (logistica-service).
// accion: CONFIRMAR, FALLAR, NO_RECIBIDA o VOLVER_A_PENDIENTE.
public record ActualizarEntregaDTO(String accion, String comprobanteUrl, String motivo, Boolean replanificable,
        java.util.List<String> fotos, boolean fotosPublicas) {
    public ActualizarEntregaDTO(String accion, String comprobanteUrl, String motivo, Boolean replanificable) {
        this(accion, comprobanteUrl, motivo, replanificable, java.util.List.of(), false);
    }
}
