package ar.edu.utn.frba.domain.importador;

import com.opencsv.CSVReader;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class OpenCSVReader implements LectorArchivo {

    @Override
    public List<String[]> leerFilas(String path) throws IOException {
        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            return reader.readAll();
        } catch (Exception e) {
            throw new IOException("Error leyendo CSV", e);
        }
    }
}
