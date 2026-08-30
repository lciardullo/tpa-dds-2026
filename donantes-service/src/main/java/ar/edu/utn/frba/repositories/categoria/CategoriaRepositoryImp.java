package ar.edu.utn.frba.repositories.categoria;

import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepositoryImp implements CategoriaRepository {
    private final CategoriaJpaRepository categoriaJpaRepository;
    private final SubCategoriaJpaRepository subCategoriaJpaRepository;

    public CategoriaRepositoryImp(CategoriaJpaRepository categoriaJpaRepository,
                                 SubCategoriaJpaRepository subCategoriaJpaRepository) {
        this.categoriaJpaRepository = categoriaJpaRepository;
        this.subCategoriaJpaRepository = subCategoriaJpaRepository;
    }

    public List<Categoria> findAll() { return categoriaJpaRepository.findAll(); }
    public Optional<Categoria> findById(Long id) {
        return categoriaJpaRepository.findById(id);
    }
    public Optional<SubCategoria> findSubCategoriaById(Long id) {
        return subCategoriaJpaRepository.findById(id);
    }
    public Categoria save(Categoria categoria) {
        return categoriaJpaRepository.save(categoria);
    }
    public SubCategoria save(SubCategoria subCategoria) {
        categoriaJpaRepository.save(subCategoria.getCategoria());
        return subCategoriaJpaRepository.save(subCategoria);
    }
}
