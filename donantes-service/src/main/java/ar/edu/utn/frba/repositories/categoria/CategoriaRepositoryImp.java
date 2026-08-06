package ar.edu.utn.frba.repositories.categoria;

import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.utils.GeneradorIdSecuencial;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class CategoriaRepositoryImp implements CategoriaRepository {
    private final List<Categoria> categorias = new ArrayList<>();
    private final GeneradorIdSecuencial idsCategoria = new GeneradorIdSecuencial();
    private final GeneradorIdSecuencial idsSubCategoria = new GeneradorIdSecuencial();

    public List<Categoria> findAll() { return new ArrayList<>(categorias); }
    public Optional<Categoria> findById(Long id) {
        return categorias.stream().filter(c -> c.getId().equals(id)).findFirst();
    }
    public Optional<SubCategoria> findSubCategoriaById(Long id) {
        return categorias.stream().flatMap(c -> c.getSubCategorias().stream())
                .filter(sub -> sub.getId().equals(id)).findFirst();
    }
    public Categoria save(Categoria categoria) {
        if (categoria.getId() == null) categoria.setId(idsCategoria.siguiente());
        if (!categorias.contains(categoria)) categorias.add(categoria);
        return categoria;
    }
    public SubCategoria save(SubCategoria subCategoria) {
        if (subCategoria.getId() == null) subCategoria.setId(idsSubCategoria.siguiente());
        save(subCategoria.getCategoria());
        return subCategoria;
    }
}
