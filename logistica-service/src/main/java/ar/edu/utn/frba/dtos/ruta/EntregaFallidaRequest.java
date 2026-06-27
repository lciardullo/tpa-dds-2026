package ar.edu.utn.frba.dtos.ruta;

public record EntregaFallidaRequest(
        String motivo,
        boolean replanificable
) {
}
