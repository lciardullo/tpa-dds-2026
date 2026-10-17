package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.services.DonantesApiService.ImportacionFila;
import com.opencsv.CSVReaderBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.*;

@Component
public class CsvDonantesReader {
    public record Fila(int numero, ImportacionFila datos, String error) {}

    public List<Fila> leer(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) throw new IllegalArgumentException("Seleccioná un archivo CSV.");
        if (archivo.getSize() > 20 * 1024 * 1024) throw new IllegalArgumentException("El archivo supera los 20 MB.");
        try (var csv = new CSVReaderBuilder(new InputStreamReader(archivo.getInputStream(),
                StandardCharsets.UTF_8.newDecoder())).withMultilineLimit(10).build()) {
            String[] cabecera = csv.readNext();
            List<String> esperada = List.of("tipopersona", "tipodoc", "documento", "nombre/razon social", "email", "telefono");
            if (cabecera == null || !Arrays.stream(cabecera).map(this::normalizar).toList().equals(esperada))
                throw new IllegalArgumentException("Cabecera inválida. Usá las seis columnas del ejemplo, separadas por comas.");
            List<Fila> filas = new ArrayList<>();
            Set<String> emails = new HashSet<>();
            String[] valores;
            while ((valores = csv.readNext()) != null) {
                if (Arrays.stream(valores).allMatch(String::isBlank)) continue;
                if (filas.size() >= 50000) throw new IllegalArgumentException("El archivo supera las 50.000 filas.");
                int numero = (int) csv.getRecordsRead();
                if (valores.length != 6) { filas.add(new Fila(numero, null, "La fila debe tener seis columnas.")); continue; }
                String email = valores[4].trim().toLowerCase(Locale.ROOT);
                var datos = new ImportacionFila(valores[0].trim().toUpperCase(Locale.ROOT), valores[1].trim().toUpperCase(Locale.ROOT),
                        valores[2].trim(), valores[3].trim(), email, valores[5].trim());
                String error = null;
                if (!(datos.tipoPersona().equals("HUMANA") && datos.tipoDoc().equals("DNI"))
                        && !(datos.tipoPersona().equals("JURIDICA") && datos.tipoDoc().equals("CUIT"))) error = "Usá HUMANA/DNI o JURIDICA/CUIT.";
                else if (datos.nombre().isBlank() || datos.documento().isBlank() || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) error = "Documento, nombre y email válido son obligatorios.";
                else if (Arrays.stream(valores).anyMatch(v -> v.length() > 255)) error = "Una columna supera los 255 caracteres.";
                else if (!emails.add(email)) error = "Email repetido dentro del archivo.";
                filas.add(new Fila(numero, datos, error));
            }
            if (filas.isEmpty()) throw new IllegalArgumentException("El archivo no contiene donantes.");
            return filas;
        } catch (IllegalArgumentException e) { throw e; }
        catch (Exception e) { throw new IllegalArgumentException("No se pudo leer el CSV. Verificá la codificación UTF-8, las comas y las comillas."); }
    }

    private String normalizar(String texto) {
        return Normalizer.normalize(texto.replace("\uFEFF", "").trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
