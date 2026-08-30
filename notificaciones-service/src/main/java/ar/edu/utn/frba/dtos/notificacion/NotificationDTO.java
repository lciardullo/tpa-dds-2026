package ar.edu.utn.frba.dtos.notificacion;

import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.notificacion.Notificacion;
import java.util.Date;

public record NotificationDTO(
    String id,
    String destinatarioId,
    String destinatarioNombre,
    TipoMedio medioTipo,
    String medioValor,
    String mensaje,
    Date fechaCreacion,
    Date fechaHoraLeida,
    Boolean leida
) {
  public static NotificationDTO from(Notificacion n) {
    return new NotificationDTO(
        n.getId(),
        n.getDestinatario().getId(),
        n.getDestinatario().getNombre(),
        n.getMedio().getTipo(),
        n.getMedio().getValor(),
        n.getMensaje(),
        n.getFechaCreacion(),
        n.getFechaHoraLeida(),
        n.getLeida()
    );
  }
}