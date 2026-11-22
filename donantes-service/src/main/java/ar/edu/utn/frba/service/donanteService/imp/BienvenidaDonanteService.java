package ar.edu.utn.frba.service.donanteService.imp;

import ar.edu.utn.frba.event.notificaciones.NotificacionOutbox;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.security.CifradoCredenciales;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;

@Service
public class BienvenidaDonanteService {
    private final DonanteRepository donantes;
    private final NotificacionOutbox outbox;
    private final String secreto;
    private final String ingreso;
    public BienvenidaDonanteService(DonanteRepository donantes, NotificacionOutbox outbox,
            @Value("${API_TOKEN:}") String secreto, @Value("${DONATRACK_PUBLIC_URL:http://localhost:8085}") String ingreso) {
        this.donantes = donantes; this.outbox = outbox; this.secreto = secreto; this.ingreso = ingreso;
    }
    public record Solicitud(String email, String password) {
        @Override public String toString() { return "SolicitudBienvenida[protegida]"; }
    }
    @Transactional
    public void notificar(Solicitud solicitud) {
        if (solicitud == null || solicitud.email() == null || solicitud.password() == null
                || solicitud.password().length() < 12 || solicitud.password().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Credenciales de bienvenida inválidas");
        String email = solicitud.email().trim().toLowerCase(Locale.ROOT);
        var encontrados = donantes.findByEmail(email);
        if (encontrados.size() != 1) throw new IllegalArgumentException("No se pudo identificar un único donante para la bienvenida");
        var donante = donantes.bloquearPorId(encontrados.getFirst().getId()).orElseThrow();
        if (donante.isBienvenidaNotificada()) return;
        var medio = donante.getMediosContacto().stream().filter(m -> m.getTipo() == ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL
                && email.equalsIgnoreCase(m.getValor())).findFirst().orElseThrow();
        String datos = "Usuario: " + email + "\nContraseña: " + solicitud.password() + "\nIngresá en: " + ingreso + "/donante/mapa";
        outbox.guardar("donante.aviso", Map.of("idExterno", donante.getId().toString(), "nombre", donante.getNombre(),
                "medioContacto", medio, "tipo", "DONANTE_BIENVENIDA", "detalle", "",
                "credencialesCifradas", CifradoCredenciales.cifrar(datos, secreto)));
        donante.setBienvenidaNotificada(true);
        donantes.save(donante);
    }
}
