package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.importador.DonanteMapper;
import ar.edu.utn.frba.domain.importador.ImportadorDonantes;
import ar.edu.utn.frba.domain.importador.LectorArchivo;
import ar.edu.utn.frba.domain.importador.OpenCSVReader;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ImportadorDonantesTest {

    @Test
    void deberiaImportarDonantesDesdeCSV() throws IOException {
        LectorArchivo lectorArchivo = new OpenCSVReader();
        ImportadorDonantes importador = new ImportadorDonantes(lectorArchivo, new DonanteMapper());

        int cantidad = importador.importar("src/main/resources/donantes_import_20000_UTF8_BOM.csv");

        assertEquals(20000, cantidad);
    }

    @Test
    void deberiaRetornarCeroSiElArchivoNoTieneFilas() throws IOException {
        LectorArchivo lectorArchivo = path -> List.of();
        ImportadorDonantes importador = new ImportadorDonantes(lectorArchivo, new DonanteMapper());

        int cantidad = importador.importar("donantes.json");

        assertEquals(0, cantidad);
    }
}
