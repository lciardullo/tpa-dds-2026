package ar.edu.utn.frba.dtos.ruta;

public record ActualizarEntregaRequest(
        AccionEntrega accion,
        String comprobanteUrl,
        String motivo,
        Boolean replanificable
) {
}
