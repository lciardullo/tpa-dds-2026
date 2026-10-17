package ar.edu.utn.frba.frontend.services.imagenes;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import javax.imageio.ImageIO;

@Service
public class ImagenesStorage {
    public static final long MAX_BYTES = 8 * 1024 * 1024;
    private final Path directorio;
    private final ObjectMapper mapper;
    public ImagenesStorage(@Value("${imagenes.directorio:${java.io.tmpdir}/donatrack-imagenes}") String directorio, ObjectMapper mapper) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize(); this.mapper = mapper;
    }
    public record Imagen(String archivo, String contentType, String propietario, boolean publica, Set<String> lectores, Instant creada) {
        public String url() { return "/imagenes/" + archivo; }
    }
    public Imagen guardar(MultipartFile archivo, String propietario, boolean publica, Set<String> lectores) {
        if (archivo == null || archivo.isEmpty()) throw new IllegalArgumentException("Elegí una foto.");
        if (archivo.getSize() > MAX_BYTES) throw new IllegalArgumentException("Cada foto puede ocupar hasta 8 MB.");
        if (propietario == null || propietario.isBlank()) throw new IllegalArgumentException("Falta identificar al usuario de la foto.");
        try (var bytes = archivo.getInputStream(); var entrada = ImageIO.createImageInputStream(bytes)) {
            var readers = ImageIO.getImageReaders(entrada);
            if (!readers.hasNext()) throw new IllegalArgumentException("El archivo no es una imagen JPEG o PNG válida.");
            var reader = readers.next();
            BufferedImage original;
            try {
                String formato = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!Set.of("jpeg", "jpg", "png").contains(formato)) throw new IllegalArgumentException("Usá una imagen JPEG o PNG.");
                reader.setInput(entrada, true, true);
                int ancho = reader.getWidth(0), alto = reader.getHeight(0);
                if (ancho <= 0 || alto <= 0 || (long) ancho * alto > 24_000_000)
                    throw new IllegalArgumentException("La foto puede tener hasta 24 megapíxeles.");
                var parametros = reader.getDefaultReadParam();
                int paso = Math.max(1, Math.max(ancho, alto) / 2048);
                parametros.setSourceSubsampling(paso, paso, 0, 0);
                original = reader.read(0, parametros);
            } finally { reader.dispose(); }
            if (original == null) throw new IllegalArgumentException("No se pudo leer la imagen.");
            double escala = Math.min(1, 2048d / Math.max(original.getWidth(), original.getHeight()));
            boolean transparente = original.getColorModel().hasAlpha();
            var limpia = new BufferedImage(Math.max(1, (int)(original.getWidth() * escala)), Math.max(1, (int)(original.getHeight() * escala)),
                    transparente ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB);
            Graphics2D g = limpia.createGraphics();
            try { g.drawImage(original, 0, 0, limpia.getWidth(), limpia.getHeight(), null); } finally { g.dispose(); }
            String extension = transparente ? "png" : "jpg";
            var imagen = new Imagen(UUID.randomUUID() + "." + extension, "image/" + (transparente ? "png" : "jpeg"),
                    propietario, publica, Set.copyOf(lectores), Instant.now());
            Files.createDirectories(directorio.resolve(".metadata"));
            Path temporal = Files.createTempFile(directorio, ".imagen-", ".tmp");
            try {
                if (!ImageIO.write(limpia, extension, temporal.toFile())) throw new IOException("No se pudo codificar la imagen");
                mover(temporal, directorio.resolve(imagen.archivo()));
                Files.writeString(directorio.resolve(".metadata").resolve(imagen.archivo() + ".json"), mapper.writeValueAsString(imagen), StandardOpenOption.CREATE_NEW);
            } finally { Files.deleteIfExists(temporal); }
            return imagen;
        } catch (IllegalArgumentException e) { throw e; }
        catch (IOException e) { throw new IllegalArgumentException("No se pudo guardar la foto. Verificá el archivo e intentá nuevamente.", e); }
    }
    public Imagen obtener(String nombre) {
        if (nombre == null || !nombre.matches("[0-9a-f-]{36}\\.(jpg|png)")) throw new NoSuchElementException("Imagen inexistente");
        try {
            if (!Files.isRegularFile(directorio.resolve(nombre))) throw new NoSuchElementException("Imagen inexistente");
            return mapper.readValue(Files.readString(directorio.resolve(".metadata").resolve(nombre + ".json")), Imagen.class);
        } catch (IOException e) { throw new NoSuchElementException("Imagen inexistente"); }
    }
    private void mover(Path origen, Path destino) throws IOException {
        try { Files.move(origen, destino, StandardCopyOption.ATOMIC_MOVE); }
        catch (AtomicMoveNotSupportedException e) { Files.move(origen, destino); }
    }
}
