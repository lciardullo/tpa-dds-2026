package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuariosRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByNombreDeUsuario(String nombreDeUsuario);
    Optional<Usuario> findByNombreDeUsuarioIgnoreCase(String nombreDeUsuario);
    boolean existsByNombreDeUsuario(String nombreDeUsuario);
}
