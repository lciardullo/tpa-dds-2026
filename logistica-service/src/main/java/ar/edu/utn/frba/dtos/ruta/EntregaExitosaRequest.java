package ar.edu.utn.frba.dtos.ruta;

public record EntregaExitosaRequest(
        String comprobanteUrl,
        java.util.List<String> fotos,
        Boolean fotosPublicas
) {
    public EntregaExitosaRequest(String comprobanteUrl) { this(comprobanteUrl, java.util.List.of(), false); }
}
