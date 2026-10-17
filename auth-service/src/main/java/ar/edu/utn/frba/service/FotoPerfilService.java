package ar.edu.utn.frba.service;

import ar.edu.utn.frba.repository.UsuariosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class FotoPerfilService {
    private final UsuariosRepository repository;
    public FotoPerfilService(UsuariosRepository repository) { this.repository = repository; }
    @Transactional(readOnly = true)
    public String obtener(String username) {
        return repository.findByNombreDeUsuarioIgnoreCase(username).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)).getFotoUrl();
    }
    @Transactional
    public void actualizar(String username, String fotoUrl) {
        if (fotoUrl == null || !fotoUrl.matches("/imagenes/[0-9a-f-]{36}\\.(jpg|png)"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto debe cargarse mediante el formulario de perfil.");
        if (repository.actualizarFoto(username, fotoUrl) != 1) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
