package ar.edu.utn.frba.dtos.ruta;

public record ActualizarEntregaRequest(
        AccionEntrega accion,
        String comprobanteUrl,
        String motivo,
        Boolean replanificable,
        java.util.List<String> fotos,
        Boolean fotosPublicas
) {
    public ActualizarEntregaRequest(AccionEntrega accion, String comprobanteUrl, String motivo, Boolean replanificable) {
        this(accion, comprobanteUrl, motivo, replanificable, java.util.List.of(), false);
    }
}
