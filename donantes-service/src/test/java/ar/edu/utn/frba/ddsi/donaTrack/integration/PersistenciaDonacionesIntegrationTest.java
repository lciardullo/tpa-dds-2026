package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.repositories.categoria.CategoriaRepositoryImp;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donacion.imp.DonacionRepositoryImp;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.donante.imp.DonanteRepositoryImp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import({DonanteRepositoryImp.class, CategoriaRepositoryImp.class, DonacionRepositoryImp.class})
class PersistenciaDonacionesIntegrationTest {

    @Autowired
    private DonanteRepository donanteRepository;
    @Autowired
    private CategoriaRepositoryImp categoriaRepository;
    @Autowired
    private DonacionRepository donacionRepository;

    @Test
    void persisteUnaDonacionConSuDonanteBienYCategoria() {
        Donante donante = new Donante("Ana", new MedioContacto(TipoMedio.EMAIL, "ana@example.com"));
        donante.setDireccion(new Direccion("Siempre Viva", "123", "CABA", "Buenos Aires"));
        donante = donanteRepository.save(donante);

        Categoria categoria = new Categoria("Alimentos", false, false);
        SubCategoria subCategoria = categoria.agregarSubCategoria("No perecederos");
        categoriaRepository.save(categoria);

        Donacion donacion = new Donacion(donante, "Donación mensual");
        donacion.agregarBien(new BienDonado("Arroz", new BigDecimal("5"), null, null,
                null, UnidadMedida.KG, subCategoria));
        Donacion persistida = donacionRepository.save(donacion);

        Donacion recuperada = donacionRepository.findById(persistida.getId()).orElseThrow();

        assertThat(recuperada.getIdDonante()).isEqualTo(donante.getId());
        assertThat(recuperada.getBienesDonados()).singleElement().satisfies(bien -> {
            assertThat(bien.getDescripcion()).isEqualTo("Arroz");
            assertThat(bien.getSubCategoria().getNombre()).isEqualTo("No perecederos");
        });
    }
}
