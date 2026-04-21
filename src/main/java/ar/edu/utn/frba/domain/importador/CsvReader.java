package ar.edu.utn.frba.domain.importador;
import java.io.IOException;
import java.util.List;

public interface CsvReader {
    List<String[]> leerFilas(String path) throws IOException;
}