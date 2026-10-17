package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuariosRepository extends JpaRepository<Usuario, UUID> {
    @org.springframework.data.jpa.repository.Query("select distinct u from Usuario u left join fetch u.roles where lower(u.nombreDeUsuario) in :emails")
    java.util.List<Usuario> buscarParaImportacion(java.util.Collection<String> emails);
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("update Usuario u set u.fotoUrl = :fotoUrl where lower(u.nombreDeUsuario) = lower(:username)")
    int actualizarFoto(String username, String fotoUrl);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Usuario u where lower(u.nombreDeUsuario) = lower(:username)")
    Optional<Usuario> buscarParaCambiarPassword(String username);
    Optional<Usuario> findByNombreDeUsuario(String nombreDeUsuario);
    Optional<Usuario> findByNombreDeUsuarioIgnoreCase(String nombreDeUsuario);
    boolean existsByNombreDeUsuario(String nombreDeUsuario);
}
