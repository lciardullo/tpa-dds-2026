package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.controller.AltaDonanteController.Solicitud;
import ar.edu.utn.frba.entities.*;
import ar.edu.utn.frba.service.ImportacionCuentasService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(showSql=false) @Import(ImportacionCuentasService.class)
class ImportacionCuentasLoteTest {
    @Autowired ImportacionCuentasService servicio;
    @Autowired UsuariosRepository usuarios;
    @Autowired RolesRepository roles;
    @Autowired jakarta.persistence.EntityManager em;
    @Test void conservaCostoDeHashYRecuperaCredencialesSinDuplicarTrasPerderRespuesta() {
        var lote = java.util.stream.IntStream.range(0, 4).mapToObj(i -> new Solicitud(UUID.randomUUID(), "Prueba " + i, "lote"+i+"@example.com", "ClaveDistinta2026!"+i)).toList();
        var resultado = servicio.importar(lote); em.flush(); em.clear();
        assertEquals(4, resultado.stream().filter(ImportacionCuentasService.Resultado::credencialesGeneradas).count());
        var cuenta = usuarios.findByNombreDeUsuario("lote0@example.com").orElseThrow();
        String hash = cuenta.getContrasenia(); assertTrue(hash.startsWith("$2a$10$"));
        assertTrue(new BCryptPasswordEncoder().matches(lote.getFirst().password(), hash));
        assertEquals(4, servicio.importar(lote).stream().filter(ImportacionCuentasService.Resultado::credencialesGeneradas).count());
        assertEquals(4, usuarios.count());
        var otroIntento = new Solicitud(UUID.randomUUID(), "Otro nombre", lote.getFirst().username(), "OtraPassword2026!");
        assertFalse(servicio.importar(List.of(otroIntento)).getFirst().credencialesGeneradas());
        assertEquals(hash, usuarios.findByNombreDeUsuario(lote.getFirst().username()).orElseThrow().getContrasenia());
    }
    @Test void cuentaDeEntidadNoSeModificaPorImportarYLimitaTamano() {
        Rol r = new Rol(); r.setNombre("ENTIDAD"); roles.save(r);
        Usuario u = new Usuario(); u.setNombreDeUsuario("entidad@example.com"); u.setContrasenia("original"); u.agregarRol(r); usuarios.saveAndFlush(u);
        assertTrue(servicio.validar(List.of("ENTIDAD@example.com")).containsKey("entidad@example.com"));
        var respuesta = servicio.importar(List.of(new Solicitud(UUID.randomUUID(), "Entidad", "entidad@example.com", "ClavePrueba2026!"))).getFirst();
        assertNotNull(respuesta.error()); assertEquals("original", u.getContrasenia()); assertEquals(1, u.getRoles().size());
        assertThrows(org.springframework.web.server.ResponseStatusException.class, () -> servicio.validar(Collections.nCopies(501,"p@example.com")));
    }
}
