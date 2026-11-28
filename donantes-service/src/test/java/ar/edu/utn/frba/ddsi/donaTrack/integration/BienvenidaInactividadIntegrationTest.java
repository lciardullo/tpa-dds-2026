package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.event.DonanteInactivoPublisher;
import ar.edu.utn.frba.event.notificaciones.*;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.donante.imp.DonanteRepositoryImp;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.EntidadBeneficiariaRepositoryImp;
import ar.edu.utn.frba.service.donanteService.imp.*;
import ar.edu.utn.frba.service.entidadService.imp.BienvenidaEntidadService;
import ar.edu.utn.frba.security.CifradoCredenciales;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.*;
import org.springframework.transaction.*;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "API_TOKEN=secreto-prueba",
        "DONATRACK_PUBLIC_URL=https://donatrackutng23.com"}, showSql = false)
@Import({BienvenidaDonanteService.class, DonanteServiceImp.class, DonanteRepositoryImp.class, DonanteInactivoPublisher.class,
        BienvenidaEntidadService.class, EntidadBeneficiariaRepositoryImp.class,
        NotificacionOutbox.class, BienvenidaInactividadIntegrationTest.JsonConfig.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class BienvenidaInactividadIntegrationTest {
    @org.springframework.boot.test.context.TestConfiguration static class JsonConfig {
        @Bean ObjectMapper objectMapper() { return JsonMapper.builder().findAndAddModules().build(); }
    }
    @Autowired BienvenidaDonanteService bienvenida;
    @Autowired BienvenidaEntidadService bienvenidaEntidad;
    @Autowired DonanteServiceImp actividad;
    @Autowired DonanteRepository donantes;
    @Autowired EntidadBeneficiariaRepository entidades;
    @Autowired NotificacionOutboxRepository eventos;
    @Autowired PlatformTransactionManager manager;
    Donante donante;
    @BeforeEach void preparar() {
        eventos.deleteAll();
        donante = donantes.save(new Donante("Ana", new MedioContacto(TipoMedio.EMAIL, java.util.UUID.randomUUID() + "@example.com")));
    }
    BienvenidaDonanteService.Solicitud solicitud() {
        return new BienvenidaDonanteService.Solicitud(donante.getMedioPreferido().getValor(), "ClavePrueba2026!");
    }

    @Test void bienvenidaPersisteUnaSolaVezYCifraUsuarioYPassword() {
        bienvenida.notificar(solicitud()); bienvenida.notificar(solicitud());
        assertEquals(1, eventos.count());
        String payload = eventos.findAll().getFirst().getPayload();
        assertFalse(payload.contains(solicitud().password()));
        var json = JsonMapper.builder().build().readTree(payload);
        String texto = CifradoCredenciales.descifrar(json.get("credencialesCifradas").asString(), "secreto-prueba");
        assertTrue(texto.contains("Usuario: " + solicitud().email()));
        assertTrue(texto.contains("Contraseña: " + solicitud().password()));
        assertTrue(texto.endsWith("Ingresá en: https://donatrackutng23.com/login"));
        assertTrue(donantes.findById(donante.getId()).orElseThrow().isBienvenidaNotificada());
        assertThrows(IllegalStateException.class, () -> CifradoCredenciales.descifrar(json.get("credencialesCifradas").asString(), "otra-clave"));
    }

    @Test void rollbackNoPierdeLaBienvenidaNiMarcaUnAvisoQueNoSeGuardo() {
        assertThrows(IllegalStateException.class, () -> new TransactionTemplate(manager).execute(status -> {
            bienvenida.notificar(solicitud()); throw new IllegalStateException("Rollback");
        }));
        assertEquals(0, eventos.count());
        assertFalse(donantes.findById(donante.getId()).orElseThrow().isBienvenidaNotificada());
        bienvenida.notificar(solicitud()); assertEquals(1, eventos.count());
    }

    @Test void bienvenidaDeEntidadGuardaUnSoloCorreoSinCredenciales() {
        var entidad = new EntidadBeneficiaria("Comedor", new Direccion("Belgrano", "123", "CABA", "Buenos Aires"),
                new MedioContacto(TipoMedio.TELEFONO, "1122334455"));
        String email = "comedor@example.invalid";
        entidad.agregarEmails(new MedioContacto(TipoMedio.EMAIL, email));
        Long id = entidades.save(entidad).getId();

        bienvenidaEntidad.notificar(id, email);
        bienvenidaEntidad.notificar(id, email);

        assertEquals(1, eventos.count());
        var evento = eventos.findAll().getFirst();
        assertEquals("entidad.bienvenida", evento.getRoutingKey());
        var json = JsonMapper.builder().build().readTree(evento.getPayload());
        assertEquals("ENTIDAD_BIENVENIDA", json.get("tipo").asString());
        assertEquals("entidad:" + id, json.get("idExterno").asString());
        assertEquals(email, json.get("medioContacto").get("valor").asString());
        assertEquals("Usuario: " + email + "\nIngresá en: https://donatrackutng23.com/login", json.get("detalle").asString());
        assertFalse(json.has("credencialesCifradas"));
    }

    @Test void avisoDeInactividadPersisteSuMarcaYNoSeRepiteAlReiniciarElServicio() {
        donante.setUltimaInteraccion(Date.from(Instant.now().minus(21, ChronoUnit.DAYS))); donantes.save(donante);
        actividad.notificarDonanteSinInteraccion(donante);
        actividad.notificarDonanteSinInteraccion(donante);
        assertEquals(1, eventos.count());
        assertNotNull(donantes.findById(donante.getId()).orElseThrow().getInteraccionConAvisoInactividad());
        assertTrue(actividad.donantesSinInteraccionEnLosUltimos20Dias().stream().noneMatch(p -> p.getId().equals(donante.getId())));
    }
}
