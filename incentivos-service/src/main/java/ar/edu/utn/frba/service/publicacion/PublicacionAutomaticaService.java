package ar.edu.utn.frba.service.publicacion;

import ar.edu.utn.frba.domain.enumeracion.EstadoPublicacion;
import ar.edu.utn.frba.domain.insignia.InsigniaObtenida;
import ar.edu.utn.frba.domain.insignia.PublicacionInsignia;
import ar.edu.utn.frba.repository.imp.PublicacionInsigniaRepository;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PublicacionAutomaticaService {
    static final String DISCORD = "DISCORD";

    private final PublicacionInsigniaRepository repository;

    public PublicacionAutomaticaService(PublicacionInsigniaRepository repository) {
        this.repository = repository;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void encolar(List<InsigniaObtenida> insignias) {
        for (InsigniaObtenida insignia : insignias) {
            var publicacion = new PublicacionInsignia();
            publicacion.setInsigniaObtenida(insignia);
            publicacion.setRedSocial(DISCORD);
            publicacion.setEstado(EstadoPublicacion.PENDIENTE);
            publicacion.setCreadaEn(LocalDateTime.now());
            publicacion.setProximoIntento(Instant.now());
            repository.save(publicacion);
        }
    }
}
