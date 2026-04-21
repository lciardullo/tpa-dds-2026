package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.donante.DonantePersona;
import ar.edu.utn.frba.domain.donante.ServicioDonantes;
import ar.edu.utn.frba.domain.medioContacto.Email;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServicioDonantesTest {

    private final MedioContacto email = new Email("donante@mail.com");

    @Test
    @DisplayName("TEST: Es posible registrar y obtener un donante")
    void registrarYObtenerDonante() {
        ServicioDonantes servicio = new ServicioDonantes();
        Donante donante = crearDonantePersona("1");

        servicio.registrarDonante(donante);

        assertEquals(donante, servicio.obtenerDonante("1"));
    }

    @Test
    @DisplayName("TEST: Es posible listar los donantes registrados")
    void listarDonantesRegistrados() {
        ServicioDonantes servicio = new ServicioDonantes();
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
        ServicioDonantes servicio = new ServicioDonantes();
        Donante donante = crearDonantePersona("1");
        servicio.registrarDonante(donante);

        servicio.eliminarDonante("1");

        assertTrue(servicio.listarDonantes().isEmpty());
        assertThrows(RuntimeException.class, () -> servicio.obtenerDonante("1"));
    }

    @Test
    @DisplayName("TEST: No se puede registrar dos veces el mismo donante")
    void noPermiteRegistrarDonanteDuplicado() {
        ServicioDonantes servicio = new ServicioDonantes();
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
        ServicioDonantes servicio = new ServicioDonantes();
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
        ServicioDonantes servicio = new ServicioDonantes();
        Donante donante = crearDonantePersona("1", null);
        donante.setId("1");

        RuntimeException excepcion = assertThrows(
                RuntimeException.class,
                () -> servicio.registrarDonante(donante)
        );
        assertEquals("Debe tener un medio de contacto preferido", excepcion.getMessage());
    }

    private Donante crearDonantePersona(String id) {
        return crearDonantePersona(id, email);
    }

    private Donante crearDonantePersona(String id, MedioContacto medioPreferido) {
        DonantePersona persona = new DonantePersona(
                "Ana",
                "Navarro",
                0,
                "28456905",
                null,
                null,
                null,
                medioPreferido
        );
        persona.agregarMedioContacto(medioPreferido);

        persona.setId(id);
        return persona;
    }
}
