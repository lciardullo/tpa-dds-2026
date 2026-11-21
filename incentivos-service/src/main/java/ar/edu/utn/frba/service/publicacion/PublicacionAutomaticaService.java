package ar.edu.utn.frba.service.publicacion;

import org.springframework.stereotype.Service;

@Service
public class PublicacionAutomaticaService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PublicacionAutomaticaService.class);

    public void publicarInsignia(
            String usuario,
            String insignia
    ) {

        log.info("Solicitud de publicación automática de insignia registrada");
    }
}
