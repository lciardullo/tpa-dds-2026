package ar.edu.utn.frba.controller;

import ar.edu.utn.frba.dtos.notificacion.NotificationDTO;
import ar.edu.utn.frba.service.notificacionService.HistorialNotificacionesService;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notificaciones/historial/{idExterno}")
@PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
public class HistorialNotificacionesController {
    private final HistorialNotificacionesService historial;

    public HistorialNotificacionesController(HistorialNotificacionesService historial) {
        this.historial = historial;
    }

    @GetMapping
    public Slice<NotificationDTO> pagina(@PathVariable String idExterno,
            @RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "20") int tamanio) {
        return historial.pagina(idExterno, pagina, tamanio);
    }

    @GetMapping("/sin-leer")
    public int sinLeer(@PathVariable String idExterno) {
        return historial.sinLeer(idExterno);
    }

    @PatchMapping("/leidas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @ar.edu.utn.frba.observability.FlowLog(event = "notifications.read", value = "Notificaciones marcadas como leídas")
    public void marcarLeidas(@PathVariable String idExterno) {
        historial.marcarLeidas(idExterno);
    }
}
