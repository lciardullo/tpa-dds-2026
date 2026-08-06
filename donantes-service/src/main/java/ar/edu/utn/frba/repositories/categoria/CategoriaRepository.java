package ar.edu.utn.frba.repositories.categoria;

import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import java.util.List;
import java.util.Optional;

public interface CategoriaRepository {
    List<Categoria> findAll();
    Optional<Categoria> findById(Long id);
    Optional<SubCategoria> findSubCategoriaById(Long id);
    Categoria save(Categoria categoria);
    SubCategoria save(SubCategoria subCategoria);
}
