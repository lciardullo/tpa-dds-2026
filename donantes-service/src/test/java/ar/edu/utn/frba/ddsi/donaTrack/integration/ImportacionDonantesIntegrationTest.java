package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter;
import ar.edu.utn.frba.repositories.donante.Interface.*;
import ar.edu.utn.frba.repositories.donante.imp.*;
import ar.edu.utn.frba.service.donanteService.imp.ImportacionDonanteService;
import ar.edu.utn.frba.service.donanteService.imp.ImportacionDonanteService.Fila;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
@Import({ImportacionDonanteService.class, DonanteRepositoryImp.class,
        DonantePersonaRepositoryImp.class, DonantePersonaJuridicaRepositoryImp.class})
class ImportacionDonantesIntegrationTest {
    @Autowired ImportacionDonanteService servicio;
    @Autowired DonanteRepository donantes;
    @Autowired DonantePersonaRepository personas;
    @Autowired DonantePersonaJuridicaRepository juridicas;
    @Autowired jakarta.persistence.EntityManager em;
    @MockitoBean IncentivosAdapter incentivos;

    @Test void persistePerfilHumanoYActualizaSinDuplicarPorEmail() {
        var primero = servicio.importar(new Fila("HUMANA", "DNI", "123", "Ana Pérez", "ANA@example.com", "111"));
        em.flush(); em.clear();
        var persona = personas.findByDonanteId(primero.donanteId()).orElseThrow();
        assertEquals("Pérez", persona.getApellido()); assertEquals("123", persona.getNumeroDocumento());
        assertNull(persona.getEdad());
        var segundo = servicio.importar(new Fila("HUMANA", "DNI", "124", "Ana Gómez", "ana@example.com", "222"));
        em.flush(); em.clear();
        assertTrue(primero.creado()); assertFalse(segundo.creado()); assertEquals(primero.donanteId(), segundo.donanteId());
        persona = personas.findByDonanteId(primero.donanteId()).orElseThrow();
        assertEquals("Gómez", persona.getApellido()); assertEquals("124", persona.getNumeroDocumento());
        assertEquals(1, donantes.findByEmail("ana@example.com").size());
        assertTrue(persona.getDonante().getMediosContacto().stream().anyMatch(m -> "222".equals(m.getValor())));
    }
    @Test void persisteJuridicaConDocumentoYConservaTipoAlReimportar() {
        var creado = servicio.importar(new Fila("JURIDICA", "CUIT", "30-123-9", "Empresa S.A.", "empresa@example.com", ""));
        em.flush(); em.clear();
        var juridica = juridicas.findByDonanteId(creado.donanteId()).orElseThrow();
        assertEquals("30-123-9", juridica.getNumeroDocumento());
        assertEquals("Empresa S.A.", juridica.getRazonSocial());
        assertThrows(IllegalArgumentException.class, () -> servicio.importar(new Fila("HUMANA", "DNI", "123", "Persona", "empresa@example.com", "")));
    }
    @Test void rechazaDatosInvalidosSinGuardar() {
        assertThrows(IllegalArgumentException.class, () -> servicio.importar(new Fila("HUMANA", "DNI", "123", "Ana", "incorrecto", "")));
        assertTrue(donantes.findAll().isEmpty());
    }

    @Test void rechazaDniEquivalenteConOtroEmailSinCrearPerfil() {
        servicio.importar(new Fila("HUMANA", "DNI", "12.345.678", "Ana Pérez", "ana@example.com", ""));
        em.flush();
        var error = assertThrows(IllegalArgumentException.class, () -> servicio.importar(
                new Fila("HUMANA", "DNI", "012345678", "Otra Persona", "otra@example.com", "")));
        assertEquals("Ya existe un donante con ese DNI.", error.getMessage());
        assertTrue(donantes.findByEmail("otra@example.com").isEmpty());
        assertEquals("12345678", personas.findAll().getFirst().getNumeroDocumento());
    }

    @Test void baseImpideDuplicadosAunqueSeOmitaLaValidacionDelServicio() {
        servicio.importar(new Fila("HUMANA", "DNI", "12345678", "Ana Pérez", "ana@example.com", ""));
        em.flush();
        var duplicado = new ar.edu.utn.frba.domain.donante.DonantePersona("Otra", "Persona", null, "12.345.678", null);
        duplicado.setDonante(new ar.edu.utn.frba.domain.donante.Donante("Otra", new ar.edu.utn.frba.domain.medioContacto.MedioContacto(
                ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL, "otra@example.com")));
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class, () -> { personas.save(duplicado); em.flush(); });
    }
}
