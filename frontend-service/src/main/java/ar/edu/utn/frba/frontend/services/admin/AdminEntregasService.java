package ar.edu.utn.frba.frontend.services.admin;

import ar.edu.utn.frba.frontend.dto.ActualizarEntregaDTO;
import ar.edu.utn.frba.frontend.services.LogisticaApiService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Set;

@Service
public class AdminEntregasService {
    private final LogisticaApiService logistica;

    public AdminEntregasService(LogisticaApiService logistica) {
        this.logistica = logistica;
    }

    public void registrar(Long rutaId, Long entregaId, String accion, String motivo, Boolean replanificable,
                          boolean regresoDeposito, List<MultipartFile> archivos, boolean publicas) {
        if (publicas || archivos != null && archivos.stream().anyMatch(a -> !a.isEmpty()))
            throw new org.springframework.security.access.AccessDeniedException("Solo la entidad beneficiaria puede cargar fotos de recepción.");
        if (accion == null || !Set.of("CONFIRMAR", "FALLAR", "NO_RECIBIDA", "VOLVER_A_PENDIENTE",
                "RESOLVER_EN_DEPOSITO", "RESOLVER_ASIGNADA", "RESOLVER_ENTREGADA").contains(accion))
            throw new IllegalArgumentException("Elegí una acción válida para la entrega.");
        var ruta = logistica.obtenerRuta(rutaId);
        if (ruta == null || ruta.entregas() == null) throw new IllegalArgumentException("No encontramos la ruta.");
        var entrega = ruta.entregas().stream().filter(e -> entregaId.equals(e.id())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("La entrega no pertenece a esa ruta."));
        if (accion.startsWith("RESOLVER_")) {
            if (!"EN_REVISION".equals(entrega.estado())) throw new IllegalArgumentException("La entrega debe estar en revisión.");
            if (motivo == null || motivo.isBlank()) throw new IllegalArgumentException("Indicá el motivo de la resolución.");
            if ("RESOLVER_EN_DEPOSITO".equals(accion) && !regresoDeposito)
                throw new IllegalArgumentException("Confirmá que la donación regresó al depósito.");
        } else if ("VOLVER_A_PENDIENTE".equals(accion)) {
            if (!regresoDeposito) throw new IllegalArgumentException("Confirmá que la donación regresó al depósito.");
            if (!Set.of("NO_RECIBIDA", "REPLANIFICABLE").contains(entrega.estado()))
                throw new IllegalArgumentException("Solo una entrega no recibida o replanificable puede volver al depósito.");
        } else if (!"EN_CURSO".equals(ruta.estado()) || !"EN_RUTA".equals(entrega.estado())) {
            throw new IllegalArgumentException("La entrega debe estar en traslado y su ruta en curso.");
        }
        if (("FALLAR".equals(accion) || "NO_RECIBIDA".equals(accion)) && (motivo == null || motivo.isBlank()))
            throw new IllegalArgumentException("Indicá el motivo de la entrega fallida o no recibida.");
        if ("FALLAR".equals(accion) && replanificable == null)
            throw new IllegalArgumentException("Indicá si la entrega puede replanificarse.");
        logistica.actualizarEntrega(rutaId, entregaId, new ActualizarEntregaDTO(accion,
                null, motivo == null ? null : motivo.trim(), "FALLAR".equals(accion) ? replanificable : null));
    }
}
