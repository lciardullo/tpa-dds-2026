package ar.edu.utn.frba.domain.importador;

import ar.edu.utn.frba.domain.donante.Donante;

import java.io.IOException;
import java.util.List;

public class ImportadorCSV {

    private final CsvReader csvReader;
    private final DonanteCSVMapper mapper;

    public ImportadorCSV(CsvReader csvReader, DonanteCSVMapper mapper) {
        this.csvReader = csvReader;
        this.mapper = mapper;
    }

    public int importar(String path) throws IOException {
        List<String[]> filas = csvReader.leerFilas(path);

        if (filas == null || filas.isEmpty()) {
            return 0;
        }

        int importados = 0;

        for (int i = 1; i < filas.size(); i++) { //arranco de 1 para saltar el header ? agregar opcion para archivos sin header ?
            Donante donante = mapper.mapear(filas.get(i));
            //TODO Aca hay que agregar al repository de TURNOS

            importados++;
        }

        return importados;
    }
}