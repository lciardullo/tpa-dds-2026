package ar.edu.utn.frba.domain.importador;
import java.io.IOException;
import java.util.List;

public interface LectorArchivo {
    List<String[]> leerFilas(String path) throws IOException;
}
