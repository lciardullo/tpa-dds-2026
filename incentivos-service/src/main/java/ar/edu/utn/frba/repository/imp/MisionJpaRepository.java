package ar.edu.utn.frba.repository.imp;

import ar.edu.utn.frba.domain.enumeracion.CategoriaDonante;
import ar.edu.utn.frba.domain.mision.Mision;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MisionJpaRepository extends JpaRepository<Mision, Long> {
  List<Mision> findByActivaTrue();
  List<Mision> findByCategoria(CategoriaDonante categoria);
  boolean existsByCategoriaAndOrdenAndEliminadaFalse(CategoriaDonante categoria, int orden);
}
