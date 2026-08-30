package ar.edu.utn.frba.repositories.categoria;

import ar.edu.utn.frba.domain.categoria.SubCategoria;
import org.springframework.data.jpa.repository.JpaRepository;

interface SubCategoriaJpaRepository extends JpaRepository<SubCategoria, Long> {
}
