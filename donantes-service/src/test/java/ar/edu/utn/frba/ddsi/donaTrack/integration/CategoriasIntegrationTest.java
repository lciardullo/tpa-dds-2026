package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.dtos.categoria.CategoriaCreateRequest;
import ar.edu.utn.frba.dtos.categoria.SubCategoriaCreateRequest;
import ar.edu.utn.frba.repositories.categoria.CategoriaRepositoryImp;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
@Import({CategoriaService.class, CategoriaRepositoryImp.class})
class CategoriasIntegrationTest {
    @Autowired CategoriaService servicio;
    @Autowired EntityManager em;

    @Test
    void agregarSubcategoriaPersisteUnaSolaFilaYDevuelveSuId() {
        var categoria = servicio.create(new CategoriaCreateRequest("Alimentos", false, true));
        var creada = servicio.addSubCategoria(categoria.id(), new SubCategoriaCreateRequest("Fideos"));
        em.flush();
        em.clear();

        var subcategorias = servicio.findById(categoria.id()).subCategorias();
        assertEquals(1, subcategorias.size());
        assertEquals(creada.id(), subcategorias.getFirst().id());
        assertEquals("Fideos", subcategorias.getFirst().nombre());
    }

    @Test
    void rechazaDuplicadosConEspaciosOMayusculasPeroPermiteOtraCategoria() {
        var primera = servicio.create(new CategoriaCreateRequest("Alimentos", false, true));
        var segunda = servicio.create(new CategoriaCreateRequest("Otros", false, false));
        servicio.addSubCategoria(primera.id(), new SubCategoriaCreateRequest("Fideos"));
        em.flush();
        em.clear();

        assertThrows(IllegalArgumentException.class, () -> servicio.addSubCategoria(
                primera.id(), new SubCategoriaCreateRequest("  fIDEOS  ")));
        servicio.addSubCategoria(segunda.id(), new SubCategoriaCreateRequest("Fideos"));
        em.flush();
        em.clear();
        assertEquals(1, servicio.findById(primera.id()).subCategorias().size());
        assertEquals(1, servicio.findById(segunda.id()).subCategorias().size());
    }

    @Test
    void laBaseTambienImpideDosSubcategoriasIgualesEnLaMismaCategoria() {
        var categoria = servicio.create(new CategoriaCreateRequest("Alimentos", false, true));
        servicio.addSubCategoria(categoria.id(), new SubCategoriaCreateRequest("Fideos"));
        em.flush();
        assertThrows(jakarta.persistence.PersistenceException.class, () -> em.createNativeQuery(
                        "insert into subcategoria (categoria_id, nombre) values (:categoria, 'Fideos')")
                .setParameter("categoria", categoria.id()).executeUpdate());
    }
}
