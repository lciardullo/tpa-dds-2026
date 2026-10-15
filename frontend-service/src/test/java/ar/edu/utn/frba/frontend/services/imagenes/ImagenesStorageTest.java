package ar.edu.utn.frba.frontend.services.imagenes;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import tools.jackson.databind.json.JsonMapper;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class ImagenesStorageTest {
    @TempDir Path directorio;
    private ImagenesStorage storage() { return new ImagenesStorage(directorio.toString(), JsonMapper.builder().findAndAddModules().build()); }
    static MockMultipartFile foto() throws Exception {
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2500, 40, BufferedImage.TYPE_INT_RGB), "png", bytes);
        return new MockMultipartFile("foto", "../../archivo.png", "image/png", bytes.toByteArray());
    }
    @Test void persisteImagenNormalizadaYPermisosAlRecrearElServicio() throws Exception {
        var imagen = storage().guardar(foto(), "entidad@example.invalid", false, Set.of("DONANTE:1"));
        var recuperada = storage().obtener(imagen.archivo());
        assertEquals(imagen, recuperada);
        assertEquals(Set.of("DONANTE:1"), recuperada.lectores());
        assertFalse(recuperada.publica());
        var contenido = ImageIO.read(directorio.resolve(imagen.archivo()).toFile());
        assertEquals(2048, contenido.getWidth());
        assertTrue(imagen.url().matches("/imagenes/[0-9a-f-]{36}\\.jpg"));
    }
    @Test void rechazaContenidoFalsoAunqueDeclareSerUnaFoto() {
        var falsa = new MockMultipartFile("foto", "foto.jpg", "image/jpeg", "<script>alert(1)</script>".getBytes());
        assertThrows(IllegalArgumentException.class, () -> storage().guardar(falsa, "usuario", true, Set.of()));
        assertThrows(java.util.NoSuchElementException.class, () -> storage().obtener("../secretos.png"));
    }
    @Test void rechazaArchivoDeMasDeOchoMbAntesDeLeerlo() {
        var archivo = org.mockito.Mockito.mock(org.springframework.web.multipart.MultipartFile.class);
        org.mockito.Mockito.when(archivo.getSize()).thenReturn(ImagenesStorage.MAX_BYTES + 1);
        assertThrows(IllegalArgumentException.class, () -> storage().guardar(archivo, "usuario", true, Set.of()));
    }
}
