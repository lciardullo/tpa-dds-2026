package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.insignia.Insignia;
import ar.edu.utn.frba.repository.imp.InsigniaJpaRepository;
import ar.edu.utn.frba.service.insignia.ImagenInsigniaService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
class ImagenInsigniaIntegrationTest {
    @Autowired InsigniaJpaRepository repository;
    @Autowired EntityManager em;
    @Test void persisteImagenYLaDevuelveEnElCatalogo() {
        var insignia = new Insignia(); insignia.setNombre("Solidaridad"); repository.saveAndFlush(insignia);
        String foto = "/imagenes/" + java.util.UUID.randomUUID() + ".png";
        var servicio = new ImagenInsigniaService(repository);
        servicio.actualizar(insignia.getId(), foto); em.flush(); em.clear();
        assertEquals(foto, repository.findById(insignia.getId()).orElseThrow().getImagenBaseUrl());
        assertEquals(foto, servicio.catalogo().getFirst().imagenBaseUrl);
    }
}
