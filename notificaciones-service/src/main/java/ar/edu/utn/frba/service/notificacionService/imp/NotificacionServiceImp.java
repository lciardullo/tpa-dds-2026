package ar.edu.utn.frba.service.notificacionService.imp;

import ar.edu.utn.frba.domain.enumeracion.TipoNotificacion;
import ar.edu.utn.frba.domain.notificacion.*;
import ar.edu.utn.frba.dtos.notificacion.NotificationCreateRequest;
import ar.edu.utn.frba.service.notificacionService.Interface.NotificacionService;
import jakarta.transaction.Transactional;
import java.util.*;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import ar.edu.utn.frba.repositories.destinatario.Interface.DestinatarioRepository;
import ar.edu.utn.frba.repositories.notificacion.Interface.NotificacionRepository;

@Service
public class NotificacionServiceImp implements NotificacionService {

    private final ResourceBundle messages;
    private final NotificacionRepository notificacionRepository;
    private final DestinatarioRepository destinatarioRepository;

    private final Map<TipoNotificacion, String> clavesMensajes = Map.ofEntries(
            Map.entry(TipoNotificacion.DONANTE_BIENVENIDA, "notificacion.mensaje.donante.bienvenida"),
            Map.entry(TipoNotificacion.ENTIDAD_BIENVENIDA, "notificacion.mensaje.entidadBeneficiaria.bienvenida"),
            Map.entry(TipoNotificacion.DONANTE_SIN_INTERACCION, "notificacion.mensaje.donante.veinteDiasSinInteraccion"),
            Map.entry(TipoNotificacion.ENTIDAD_DONACION_ASIGNADA, "notificacion.mensaje.entidadBeneficiaria.asignoDonacion"),
            Map.entry(TipoNotificacion.DONANTE_DONACION_ASIGNADA, "notificacion.mensaje.donante.asignoDonacion"),
            Map.entry(TipoNotificacion.ENTIDAD_RUTA_INICIADA, "notificacion.mensaje.entidadBeneficiaria.rutaIniciada"),
            Map.entry(TipoNotificacion.DONANTE_RUTA_INICIADA, "notificacion.mensaje.donante.rutaIniciada"),
            Map.entry(TipoNotificacion.ENTIDAD_ENTREGA_EXITOSA, "notificacion.mensaje.entidadBeneficiaria.entregaExitosa"),
            Map.entry(TipoNotificacion.DONANTE_ENTREGA_EXITOSA, "notificacion.mensaje.donante.entregaExitosa"),
            Map.entry(TipoNotificacion.ENTIDAD_ENTREGA_FALLIDA, "notificacion.mensaje.entidadBeneficiaria.entregaFallida"),
            Map.entry(TipoNotificacion.DONANTE_ENTREGA_FALLIDA, "notificacion.mensaje.donante.entregaFallida"),
            Map.entry(TipoNotificacion.ADMIN_ENTREGA_FALLIDA, "notificacion.mensaje.admin.entregaFallida"),
            Map.entry(TipoNotificacion.DONANTE_MISION_CUMPLIDA, "notificacion.mensaje.donante.cumplioMision"),
            Map.entry(TipoNotificacion.DONANTE_CAMBIO_CATEGORIA, "notificacion.mensaje.donante.cambioCategoria")
    );

    public NotificacionServiceImp(NotificacionRepository notificacionRepository,
                                  DestinatarioRepository destinatarioRepository) {
        this.messages = ResourceBundle.getBundle("messages", Locale.of("es"));
        this.notificacionRepository = notificacionRepository;
        this.destinatarioRepository = destinatarioRepository;
    }

    @Override
    @Transactional
    public Notificacion crearNotificacion(NotificationCreateRequest request) {
        if (request.tipo() == TipoNotificacion.DONANTE_BIENVENIDA
                && (request.credencialesCifradas() == null || request.credencialesCifradas().isBlank()
                || request.medioContacto() == null || request.medioContacto().getTipo() != ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL))
            throw new IllegalArgumentException("La bienvenida requiere un email y credenciales protegidas");
        Destinatario destinatario = destinatarioRepository.findByIdExterno(request.idExterno())
            .orElseGet(() -> destinatarioRepository.save(
                new Destinatario(request.idExterno(), request.nombre())));

        String mensaje = obtenerMensajeSegunTipo(request.tipo(), request.nombre(), request.detalle());

        Notificacion notificacion = new Notificacion(destinatario, mensaje, request.medioContacto());
        if (request.medioContacto() != null && request.medioContacto().getTipo() == ar.edu.utn.frba.domain.enumeracion.TipoMedio.PORTAL)
            notificacion.setEstadoEnvio("DISPONIBLE_EN_PORTAL");
        if (request.tipo() == TipoNotificacion.DONANTE_BIENVENIDA) notificacion.setCredencialesCifradas(request.credencialesCifradas());
        notificacion.setTraceParent(ar.edu.utn.frba.observability.TraceContext.capture());
        return notificacionRepository.save(notificacion);
    }


    private String obtenerMensajeSegunTipo(TipoNotificacion tipo, String nombre, String detalle) {
        String clave = clavesMensajes.get(tipo);

        if (clave == null) {
            throw new IllegalArgumentException("Tipo de notificación no soportado: " + tipo);
        }

        return MessageFormat.format(messages.getString(clave), nombre, detalle == null ? "" : detalle);
    }

    @Override
    public List<Notificacion> listarTodas() {
        return notificacionRepository.findAll();
    }

    @Override
    public List<Notificacion> listarPorDestinatario(String destinatarioId) {
        return notificacionRepository.findByDestinatarioId(destinatarioId);
    }
    @Override
    @Transactional
    public Notificacion marcarComoLeida(String id) {
        Notificacion notificacion = notificacionRepository.findParaActualizar(id)
            .orElseThrow(() -> new NoSuchElementException("Notificación no encontrada: " + id));

        notificacion.marcarComoLeida();
        notificacion.setFechaHoraLeida(new Date());

        return notificacion; // dirty checking guarda el cambio
    }
}
