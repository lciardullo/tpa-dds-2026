package ar.edu.utn.frba.service.notificacionService;

import ar.edu.utn.frba.domain.notificacion.NotiSender;
import ar.edu.utn.frba.repositories.notificacion.Interface.NotificacionRepository;
import org.springframework.stereotype.Component;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.data.domain.PageRequest;
import org.slf4j.*;
import java.time.Instant;

@Component
@ConditionalOnProperty(name = "donnatrack.envios.enabled", matchIfMissing = true)
public class EnvioNotificacionesDispatcher {
    private static final Logger log = LoggerFactory.getLogger(EnvioNotificacionesDispatcher.class);
    private final NotificacionRepository repository;
    private final NotiSender sender;
    private final TransactionTemplate tx;
    private final String secreto;
    public EnvioNotificacionesDispatcher(NotificacionRepository repository, NotiSender sender, PlatformTransactionManager manager) {
        this(repository, sender, manager, "");
    }
    @org.springframework.beans.factory.annotation.Autowired
    public EnvioNotificacionesDispatcher(NotificacionRepository repository, NotiSender sender, PlatformTransactionManager manager,
            @org.springframework.beans.factory.annotation.Value("${API_TOKEN:}") String secreto) {
        this.repository = repository; this.sender = sender; this.tx = new TransactionTemplate(manager); this.secreto = secreto;
    }
    @Scheduled(fixedDelayString = "${donnatrack.envios.interval-ms:3000}")
    public void despachar() {
        for (int i = 0; i < 25; i++) {
            Boolean procesado = tx.execute(status -> {
                var pendientes = repository.pendientes(Instant.now(), PageRequest.of(0, 1));
                if (pendientes.isEmpty()) return false;
                var n = pendientes.getFirst();
                n.setIntentosEnvio(n.getIntentosEnvio() + 1);
                try (var scope = ar.edu.utn.frba.observability.TraceContext.restore(n.getTraceParent())) {
                    var envio = n;
                    if (n.getCredencialesCifradas() != null) {
                        String credenciales = ar.edu.utn.frba.security.CifradoCredenciales.descifrar(n.getCredencialesCifradas(), secreto);
                        envio = new ar.edu.utn.frba.domain.notificacion.Notificacion(n.getDestinatario(), n.getMensaje() + "\n\n" + credenciales, n.getMedio());
                    }
                    sender.enviarNotificacion(envio);
                    n.setCredencialesCifradas(null);
                    ar.edu.utn.frba.observability.Telemetry.count("donatrack.notification.deliveries", "send", "success", 1);
                    log.info("Notificacion enviada: operation=notification.send event_id={} channel={} outcome=success attempts={}",
                            n.getEventoId(), n.getMedio().getTipo(), n.getIntentosEnvio());
                    n.setEstadoEnvio("ENVIADA"); n.setEnviadaEn(Instant.now()); n.setUltimoErrorEnvio(null);
                } catch (Exception e) {
                    n.setProximoIntento(Instant.now().plusSeconds(Math.min(3600, 5L << Math.min(n.getIntentosEnvio(), 10))));
                    n.setUltimoErrorEnvio(e.getClass().getSimpleName());
                    ar.edu.utn.frba.observability.Telemetry.count("donatrack.notification.deliveries", "send", "retry", 1);
                    var failure = NotificationFailure.describe(e);
                    log.warn("Fallo al enviar notificacion: operation=notification.send event_id={} channel={} outcome=retry attempts={} error_type={} cause_type={} reason={} smtp_code={}",
                            n.getEventoId(), n.getMedio().getTipo(), n.getIntentosEnvio(),
                            e.getClass().getSimpleName(), failure.causeType(), failure.reason(), failure.smtpCode());
                }
                return true;
            });
            if (!Boolean.TRUE.equals(procesado)) return;
        }
    }
}
