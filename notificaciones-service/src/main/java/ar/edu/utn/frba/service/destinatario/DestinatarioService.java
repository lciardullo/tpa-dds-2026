package ar.edu.utn.frba.service.destinatario;

import ar.edu.utn.frba.domain.notificacion.Destinatario;
import ar.edu.utn.frba.dtos.notificacion.DestinatarioCreateRequest;
import jakarta.transaction.Transactional;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import ar.edu.utn.frba.repositories.destinatario.Interface.DestinatarioRepository;

@Service
public class DestinatarioService {

  private final DestinatarioRepository destinatarioRepository;

  public DestinatarioService(DestinatarioRepository destinatarioRepository) {
    this.destinatarioRepository = destinatarioRepository;
  }

  public Destinatario crear(DestinatarioCreateRequest request) {
    Destinatario destinatario = new Destinatario(request.idExterno(), request.nombre());
    return destinatarioRepository.save(destinatario);
  }

  public java.util.List<Destinatario> listar() {
    return destinatarioRepository.findAll();
  }

  public void eliminar(String id) {
    if (!destinatarioRepository.existsById(id)) {
      throw new NoSuchElementException("Destinatario no encontrado: " + id);
    }
    destinatarioRepository.deleteById(id);
  }

  @Transactional
  public Destinatario actualizar(String id, DestinatarioCreateRequest request) {
    Destinatario destinatario = destinatarioRepository.findById(id)
        .orElseThrow(() -> new NoSuchElementException("Destinatario no encontrado: " + id));

    // Si cambia el idExterno, verificar que no choque con otro destinatario
    if (!destinatario.getIdExterno().equals(request.idExterno())) {
      destinatarioRepository.findByIdExterno(request.idExterno())
          .ifPresent(otro -> {
            throw new IllegalStateException(
                "Ya existe un destinatario con idExterno: " + request.idExterno());
          });
    }

    destinatario.setIdExterno(request.idExterno());
    destinatario.setNombre(request.nombre());

    return destinatario;
  }
}
