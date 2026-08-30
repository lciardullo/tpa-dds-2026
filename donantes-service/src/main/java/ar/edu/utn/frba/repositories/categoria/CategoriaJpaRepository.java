package ar.edu.utn.frba.repositories.categoria;

import ar.edu.utn.frba.domain.categoria.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

interface CategoriaJpaRepository extends JpaRepository<Categoria, Long> {
}
