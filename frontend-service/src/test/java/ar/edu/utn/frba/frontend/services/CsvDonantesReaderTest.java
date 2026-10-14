package ar.edu.utn.frba.frontend.services;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;

class CsvDonantesReaderTest {
    private final CsvDonantesReader lector = new CsvDonantesReader();
    static final String HEADER = "TipoPersona,TipoDoc,Documento,Nombre/Razón Social,Email,Teléfono\n";
    static MockMultipartFile archivo(String csv) {
        return new MockMultipartFile("archivo", "donantes.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8));
    }
    @Test void leeBomComillasYAcentosConTelefonoOpcional() {
        var filas = lector.leer(archivo("\uFEFF" + HEADER + "HUMANA,DNI,123,\"Ana, Pérez\",ANA@example.com,\n"));
        assertEquals(1, filas.size());
        assertEquals("Ana, Pérez", filas.getFirst().datos().nombre());
        assertEquals("ana@example.com", filas.getFirst().datos().email());
        assertNull(filas.getFirst().error());
    }
    @Test void informaFilasInvalidasYEmailsRepetidos() {
        var filas = lector.leer(archivo(HEADER + "HUMANA,DNI,123,Ana,ana@example.com,\n"
                + "HUMANA,DNI,124,Otra,ANA@example.com,\nHUMANA,DNI,125,Sin email,no,\nmal,formada\n"));
        assertNull(filas.get(0).error());
        assertNotNull(filas.get(1).error()); assertNotNull(filas.get(2).error()); assertNotNull(filas.get(3).error());
    }
    @Test void rechazaCabeceraIncorrectaYCsvRotoAntesDeImportar() {
        assertThrows(IllegalArgumentException.class, () -> lector.leer(archivo("Email,Nombre\na@a.com,Ana")));
        assertThrows(IllegalArgumentException.class, () -> lector.leer(archivo(HEADER + "HUMANA,DNI,123,\"sin cierre,a@a.com,")));
    }
    @Test void admiteVeinteMilFilas() {
        var csv = new StringBuilder(HEADER);
        for (int i = 0; i < 20000; i++) csv.append("HUMANA,DNI,").append(i).append(",Persona ").append(i).append(",p").append(i).append("@ejemplo.com,\n");
        var filas = lector.leer(archivo(csv.toString()));
        assertEquals(20000, filas.size());
        assertTrue(filas.stream().allMatch(f -> f.error() == null));
    }
}
