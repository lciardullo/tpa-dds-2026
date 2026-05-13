package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.domain.enumeracion.TipoDonante;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.service.donanteService.imp.DonantePersonaServiceImp;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class ServicioDonantesTest {

    private final MedioContacto email = new MedioContacto(TipoMedio.EMAIL, "donante@mail.com");

    @Test
    @DisplayName("TEST: Es posible registrar y obtener un donante")
    void registrarYObtenerDonante() {
        DonantePersonaServiceImp servicio = new DonantePersonaServiceImp();
        Donante donante = crearDonantePersona("1");

        servicio.registrarDonante(donante);

        assertEquals(donante, servicio.obtenerDonante("1"));
    }

    @Test
    @DisplayName("TEST: Es posible listar los donantes registrados")
    void listarDonantesRegistrados() {
        DonantePersonaServiceImp servicio = new DonantePersonaServiceImp();
        Donante primerDonante = crearDonantePersona("1");
        Donante segundoDonante = crearDonantePersona("2");

        servicio.registrarDonante(primerDonante);
        servicio.registrarDonante(segundoDonante);

        assertEquals(2, servicio.listarDonantes().size());
        assertTrue(servicio.listarDonantes().contains(primerDonante));
        assertTrue(servicio.listarDonantes().contains(segundoDonante));
    }

    @Test
    @DisplayName("TEST: Es posible eliminar un donante registrado")
    void eliminarDonanteRegistrado() {
        DonantePersonaServiceImp servicio = new DonantePersonaServiceImp();
        Donante donante = crearDonantePersona("1");
        servicio.registrarDonante(donante);

        servicio.eliminarDonante("1");

        assertTrue(servicio.listarDonantes().isEmpty());
        assertThrows(RuntimeException.class, () -> servicio.obtenerDonante("1"));
    }

    @Test
    @DisplayName("TEST: No se puede registrar dos veces el mismo donante")
    void noPermiteRegistrarDonanteDuplicado() {
        DonantePersonaServiceImp servicio = new DonantePersonaServiceImp();
        Donante donante = crearDonantePersona("1");
        Donante donanteDuplicado = crearDonantePersona("1");

        servicio.registrarDonante(donante);

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> servicio.registrarDonante(donanteDuplicado)
        );
        assertEquals("Ya existe un donante con ese ID", excepcion.getMessage());
    }

    @Test
    @DisplayName("TEST: No se puede registrar un donante sin ID")
    void noPermiteRegistrarDonanteSinId() {
        DonantePersonaServiceImp servicio = new DonantePersonaServiceImp();
        Donante donante = crearDonantePersona("");

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> servicio.registrarDonante(donante)
        );
        assertEquals("El donante debe tener un ID", excepcion.getMessage());
    }

    @Test
    @DisplayName("TEST: No se puede registrar un donante sin medio preferido")
    void noPermiteRegistrarDonanteSinMedioPreferido() {
        DonantePersonaServiceImp servicio = new DonantePersonaServiceImp();
        Donante donante = crearDonantePersona("1");
        donante.setMedioPreferido(null);

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> servicio.registrarDonante(donante)
        );
        assertEquals("Debe tener un medio de contacto preferido", excepcion.getMessage());
    }

    private Donante crearDonantePersona(String id) {
        DonantePersona persona = new DonantePersona(
                "Ana",
                "Navarro",
                new Date(),
                "28456905",
                null
        );

        Donante donante = new Donante(TipoDonante.PERSONA, email);
        donante.setId(id);
        donante.setDonantePersona(persona);
        return donante;
    }
}
