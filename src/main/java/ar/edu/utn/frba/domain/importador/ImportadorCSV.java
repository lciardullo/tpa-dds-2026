package ar.edu.utn.frba.domain.importador;

import ar.edu.utn.frba.domain.donante.Donante;

import java.util.List;

public class ImportadorCSV {

    public ImportadorCSV() {
    }

    public List<Donante> importar(ArchivoCSV archivo) {
        return procesarPlanilla(archivo);
    }

    public List<Donante> procesarPlanilla(ArchivoCSV archivo) {
        return null;
    }
}
