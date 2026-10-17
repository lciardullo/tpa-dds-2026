package ar.edu.utn.frba.repository;

import ar.edu.utn.frba.entities.Permiso;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PermisosRepository extends JpaRepository<Permiso, UUID> {
    Optional<Permiso> findByNombre(String nombre);
}
