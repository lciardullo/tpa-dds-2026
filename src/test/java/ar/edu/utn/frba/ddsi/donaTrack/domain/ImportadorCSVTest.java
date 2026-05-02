package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.importador.CsvReader;
import ar.edu.utn.frba.domain.importador.DonanteCSVMapper;
import ar.edu.utn.frba.domain.importador.ImportadorCSV;
import ar.edu.utn.frba.domain.importador.OpenCSVReader;

public class ImportadorCSVTest {

    public static void main(String[] args) {
        try {
            String path = "src/main/resources/donantes_import_20000_UTF8_BOM.csv";
            CsvReader reader = new OpenCSVReader();
            DonanteCSVMapper mapper = new DonanteCSVMapper();

            ImportadorCSV importador = new ImportadorCSV(reader, mapper);

            int cantidad = importador.importar(path);

            System.out.println("Importación terminada");
            System.out.println("Total importados: " + cantidad);

        } catch (Exception e) {
            System.err.println("Error durante la importación:");
        }
    }
}