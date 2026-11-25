package ar.edu.utn.frba.service.entidadService.imp;

import ar.edu.utn.frba.event.notificaciones.NotificacionOutbox;
import ar.edu.utn.frba.exceptions.BusinessException;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class BienvenidaEntidadService {
    private final EntidadBeneficiariaRepository entidades;
    private final NotificacionOutbox outbox;
    private final String routingKey;
    private final String urlIngreso;

    public BienvenidaEntidadService(EntidadBeneficiariaRepository entidades, NotificacionOutbox outbox,
            @Value("${donnatrack.events.routing-keys.bienvenida-entidad}") String routingKey,
            @Value("${DONATRACK_PUBLIC_URL:http://localhost:8085}") String urlPublica) {
        this.entidades = entidades;
        this.outbox = outbox;
        this.routingKey = routingKey;
        this.urlIngreso = urlPublica + "/login";
    }

    @Transactional
    public void notificar(Long entidadId, String email) {
        var entidad = entidades.bloquearPorId(entidadId)
                .orElseThrow(() -> new ResourceNotFoundException("Entidad beneficiaria no encontrada"));
        if (Boolean.TRUE.equals(entidad.getBienvenidaNotificada())) return;

        var medio = entidad.getMails().stream().filter(m -> m.getValor().equalsIgnoreCase(email))
                .findFirst().orElseThrow(() -> new BusinessException("El email no pertenece a la entidad beneficiaria"));
        String detalle = "Usuario: " + medio.getValor() + "\nIngresá en: " + urlIngreso;
        // El correo no forma parte del historial del portal, donde entidades y donantes comparten IDs numéricos.
        outbox.guardar(routingKey, Map.of("idExterno", "entidad:" + entidad.getId(),
                "nombre", entidad.getRazonSocial(), "medioContacto", medio,
                "tipo", "ENTIDAD_BIENVENIDA", "detalle", detalle));
        entidad.setBienvenidaNotificada(true);
    }
}
