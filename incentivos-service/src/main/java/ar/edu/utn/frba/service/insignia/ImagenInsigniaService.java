package ar.edu.utn.frba.service.insignia;

import ar.edu.utn.frba.dto.response.InsigniaResponse;
import ar.edu.utn.frba.repository.imp.InsigniaJpaRepository;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ImagenInsigniaService {
    private final InsigniaJpaRepository repository;
    public ImagenInsigniaService(InsigniaJpaRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true)
    public List<InsigniaResponse> catalogo() {
        return repository.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(i -> {
            var r = new InsigniaResponse(); r.id = i.getId(); r.nombre = i.getNombre(); r.descripcion = i.getDescripcion(); r.imagenBaseUrl = i.getImagenBaseUrl(); return r;
        }).toList();
    }
    @Transactional
    public void actualizar(Long id, String imagenUrl) {
        if (imagenUrl == null || !imagenUrl.matches("/imagenes/[0-9a-f-]{36}\\.(jpg|png)")) throw new IllegalArgumentException("Cargá una imagen JPEG o PNG.");
        repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("No existe la insignia elegida")).setImagenBaseUrl(imagenUrl);
    }
}
