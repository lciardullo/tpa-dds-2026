package ar.edu.utn.frba.config;

import ar.edu.utn.frba.domain.notificacion.NotiSender;
import org.springframework.context.annotation.*;

@Configuration
public class EnvioNotificacionesConfig {
    @Bean public NotiSender notiSender() { return new NotiSender(); }
}
