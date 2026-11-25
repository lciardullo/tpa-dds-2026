package ar.edu.utn.frba.service.publicacion;

import ar.edu.utn.frba.domain.enumeracion.EstadoPublicacion;
import ar.edu.utn.frba.repository.imp.PublicacionInsigniaRepository;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

@Component
public class PublicacionInsigniaDispatcher {
    private static final Logger log = LoggerFactory.getLogger(PublicacionInsigniaDispatcher.class);

    private final PublicacionInsigniaRepository repository;
    private final PublicacionInsigniaService publicador;

    public PublicacionInsigniaDispatcher(PublicacionInsigniaRepository repository,
                                         PublicacionInsigniaService publicador) {
        this.repository = repository;
        this.publicador = publicador;
    }

    @Scheduled(fixedDelay = 1000, scheduler = "publicacionesScheduler")
    @Transactional
    public void despachar() {
        var pendientes = repository.pendientes(
                PublicacionAutomaticaService.DISCORD, EstadoPublicacion.PENDIENTE, Instant.now(), PageRequest.of(0, 1));
        if (pendientes.isEmpty()) return;

        var publicacion = pendientes.getFirst();
        var logro = publicacion.getInsigniaObtenida();
        String nombre = logro.getDonante().getNombre();
        String insignia = logro.getInsignia().getNombre();
        try {
            publicador.publicarInsignia(
                    nombre == null || nombre.isBlank() ? "Donante" : nombre,
                    insignia == null || insignia.isBlank() ? "Misión completada" : insignia,
                    logro.getInsignia().getImagenBaseUrl());
            publicacion.marcarPublicada();
            log.info("Publicación automática {} confirmada en Discord", publicacion.getId());
        } catch (RestClientException error) {
            publicacion.setProximoIntento(Instant.now().plusSeconds(60));
            log.warn("No se confirmó la publicación automática {} en Discord ({}). Se reintentará",
                    publicacion.getId(), error.getClass().getSimpleName());
        }
    }
}
