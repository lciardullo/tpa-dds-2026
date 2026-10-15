package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.donante.*;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.repositories.donante.Interface.*;
import ar.edu.utn.frba.repositories.donante.imp.*;
import ar.edu.utn.frba.service.donanteService.imp.BusquedaDonantesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
@Import({BusquedaDonantesService.class, DonantePersonaRepositoryImp.class, DonantePersonaJuridicaRepositoryImp.class})
class BusquedaDonantesIntegrationTest {
    @Autowired BusquedaDonantesService busqueda;
    @Autowired DonantePersonaRepository personas;
    @Autowired DonantePersonaJuridicaRepository juridicas;
    @Autowired jakarta.persistence.EntityManager em;

    DonantePersona persona(String dni) {
        var p = new DonantePersona("Ana", "Pérez", null, dni, null);
        p.setDonante(new Donante("Ana", new MedioContacto(TipoMedio.EMAIL, dni + "@example.com")));
        return personas.save(p);
    }

    @Test void filtraPorPrefijoNormalizadoYLimitaLaConsultaADiez() {
        for (int i = 0; i < 15; i++) persona("301230" + String.format("%02d", i));
        persona("42905239"); em.flush(); em.clear();
        var opciones = busqueda.buscar("30.123");
        assertEquals(10, opciones.size());
        assertTrue(opciones.stream().allMatch(p -> p.dni().startsWith("30123")));
        assertEquals("30123000", opciones.getFirst().dni());
        var exacta = busqueda.buscar("030123014");
        assertEquals(1, exacta.size()); assertEquals("30123014", exacta.getFirst().dni());
        assertEquals(exacta.getFirst(), busqueda.porId(exacta.getFirst().id()).orElseThrow());
        assertTrue(busqueda.buscar("123").isEmpty());
    }

    @Test void noDevuelvePersonasAlAbrirOVaciarLaBusqueda() {
        persona("30123456");
        assertTrue(busqueda.buscar("").isEmpty());
        assertTrue(busqueda.buscar("30").isEmpty());
        assertTrue(busqueda.buscar("  ").isEmpty());
        assertThrows(IllegalArgumentException.class, () -> busqueda.buscar("x".repeat(101)));
    }

    @Test void mantieneBusquedaDePersonasJuridicasSinInterpretarComodines() {
        var p = new DonantePersonaJuridica(null, "Fundación Ejemplo");
        p.setDonante(new Donante("Fundación Ejemplo", new MedioContacto(TipoMedio.EMAIL, "fundacion@example.com"), TipoDonante.JURIDICA));
        juridicas.save(p); em.flush();
        var opciones = busqueda.buscar("fun");
        assertEquals(1, opciones.size()); assertEquals(p.getDonante().getId(), opciones.getFirst().id());
        assertTrue(busqueda.buscar("fun%").isEmpty());
        assertEquals(opciones.getFirst(), busqueda.porId(opciones.getFirst().id()).orElseThrow());
    }
}
