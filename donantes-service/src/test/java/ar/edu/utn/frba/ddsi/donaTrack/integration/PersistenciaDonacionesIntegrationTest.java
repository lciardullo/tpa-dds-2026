package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donacion.Segmentador;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.Necesidad;
import ar.edu.utn.frba.domain.enumeracion.Frecuencia;
import ar.edu.utn.frba.domain.enumeracion.TipoNecesidad;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.repositories.categoria.CategoriaRepositoryImp;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donacion.imp.DonacionRepositoryImp;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.donante.imp.DonanteRepositoryImp;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadExtraoridinariaRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.NecesidadRecurrenteRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.EntidadBeneficiariaRepositoryImp;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.NecesidadExtraordinariaRepositoryImp;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.NecesidadRecurrenteRepositoryImp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import({
        DonanteRepositoryImp.class,
        CategoriaRepositoryImp.class,
        DonacionRepositoryImp.class,
        EntidadBeneficiariaRepositoryImp.class,
        NecesidadRecurrenteRepositoryImp.class,
        NecesidadExtraordinariaRepositoryImp.class
})
class PersistenciaDonacionesIntegrationTest {

    @Autowired
    private DonanteRepository donanteRepository;
    @Autowired
    private CategoriaRepositoryImp categoriaRepository;
    @Autowired
    private DonacionRepository donacionRepository;
    @Autowired
    private EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    @Autowired
    private NecesidadRecurrenteRepository necesidadRecurrenteRepository;
    @Autowired
    private NecesidadExtraoridinariaRepository necesidadExtraordinariaRepository;

    @Autowired
    private jakarta.persistence.EntityManager entityManager;

    @Test
    void protegeElEstadoEntregadaDespuesDeRecargarDesdeLaBase() {
        var donante = donanteRepository.save(new Donante("QA estado final",
                new MedioContacto(TipoMedio.EMAIL, "estado-final@example.invalid")));
        var categoria = new Categoria("Estado final QA", false, false);
        var subCategoria = categoria.agregarSubCategoria("Bien QA");
        categoriaRepository.save(categoria);
        var donacion = new Donacion(donante, "Prueba estado final");
        donacion.agregarBien(new BienDonado("Bien", BigDecimal.ONE, null, null, null,
                UnidadMedida.UNIDAD, subCategoria));
        donacion = donacionRepository.save(donacion);
        Long id = donacionRepository.saveSegmentadas(donacion, Segmentador.segmentarDonacion(donacion)).getFirst().getId();
        var service = new ar.edu.utn.frba.service.donacionService.imp.DonacionServiceImp(donacionRepository,
                entidadBeneficiariaRepository, org.mockito.Mockito.mock(ar.edu.utn.frba.service.categoria.CategoriaService.class),
                donanteRepository);
        var segmento = donacionRepository.findSegmentadaById(id).orElseThrow();
        segmento.transicionarA(new ar.edu.utn.frba.domain.estadoDonaciones.Asignada(), null);
        donacionRepository.saveSegmentadaIndividual(segmento);
        entityManager.flush();
        entityManager.clear();
        org.junit.jupiter.api.Assertions.assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                () -> service.marcarEntregada(id));
        service.marcarListaParaEntregar(id);
        entityManager.flush();
        entityManager.clear();
        service.marcarEnTraslado(id);
        entityManager.flush();
        entityManager.clear();
        service.marcarEntregada(id);
        entityManager.flush();
        entityManager.clear();

        List<java.util.function.Consumer<Long>> cambios = List.of(service::marcarListaParaEntregar,
                service::marcarEnTraslado, service::marcarEnDeposito, service::marcarEntregaFallida,
                service::replanificar, service::marcarEntregada);
        for (var cambio : cambios) {
            org.junit.jupiter.api.Assertions.assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                    () -> cambio.accept(id));
            entityManager.flush();
            entityManager.clear();
            var recargada = donacionRepository.findSegmentadaById(id).orElseThrow();
            assertThat(recargada.getEstadoActual().getNombre()).isEqualTo("Entregada");
            assertThat(recargada.getHistorialDeEstados()).hasSize(5);
            entityManager.clear();
        }
    }

    @Test
    void rankingRealAsignacionYRecargaMantienenLaEntidadYElEstado() {
        var donante = donanteRepository.save(new Donante("QA", new MedioContacto(TipoMedio.EMAIL, "qa@example.invalid")));
        var categoria = new Categoria("Abrigo QA", false, false);
        var subCategoria = categoria.agregarSubCategoria("Camperas QA");
        categoriaRepository.save(categoria);
        var entidad = new EntidadBeneficiaria("Entidad QA", new Direccion("Prueba", "1", "CABA", "Buenos Aires"),
                new MedioContacto(TipoMedio.TELEFONO, "1100000000"));
        entidad.agregarEmails(new MedioContacto(TipoMedio.EMAIL, "entidad@example.invalid"));
        entidad.agregarNecesidadesExtraordinarias(new Necesidad(TipoNecesidad.EXTRAORDINARIA, subCategoria, "Abrigo", 5.0, null));
        entidad = entidadBeneficiariaRepository.save(entidad);
        var donacion = new Donacion(donante, "Asignación QA");
        donacion.agregarBien(new BienDonado("Campera", BigDecimal.ONE, null, null, null, UnidadMedida.UNIDAD, subCategoria));
        donacion = donacionRepository.save(donacion);
        var segmento = donacionRepository.saveSegmentadas(donacion, Segmentador.segmentarDonacion(donacion)).getFirst();
        Long segmentoId = segmento.getId();
        Long entidadId = entidad.getId();
        entityManager.flush();
        entityManager.clear();

        var selector = new ar.edu.utn.frba.domain.asignacion.SelectorDeAsignaciones(List.of(
                new ar.edu.utn.frba.domain.asignacion.AlgoritmoCompatibilidadSemantica(),
                new ar.edu.utn.frba.domain.asignacion.AlgoritmoPrioridadSubAtendidos()));
        var rankings = new ar.edu.utn.frba.service.asignacionDeDonacionesService.imp.AsignacionDeDonacionesServiceImp(
                donacionRepository, entidadBeneficiariaRepository, selector);
        var ranking = rankings.obtenerRankingDeAsignacion(segmentoId, ar.edu.utn.frba.domain.enumeracion.TipoAlgoritmoAsignacion.TODOS);
        assertThat(ranking.coincidencias()).singleElement().satisfies(c -> assertThat(c.entidad().id()).isEqualTo(entidadId));
        entityManager.flush();
        entityManager.clear();

        var publisher = org.mockito.Mockito.mock(ar.edu.utn.frba.event.DonacionAsignadaPublisher.class);
        var incentivos = org.mockito.Mockito.mock(ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter.class);
        var asignaciones = new ar.edu.utn.frba.service.entidadService.imp.EntidadBeneficiariaServiceImp(
                entidadBeneficiariaRepository, donacionRepository, donanteRepository, publisher, incentivos);
        asignaciones.asignarDonacion(entidadId, segmentoId);
        entityManager.flush();
        entityManager.clear();

        var listado = new ar.edu.utn.frba.service.donacionService.imp.DonacionServiceImp(donacionRepository,
                entidadBeneficiariaRepository, org.mockito.Mockito.mock(ar.edu.utn.frba.service.categoria.CategoriaService.class), donanteRepository);
        var recargada = listado.findSegmentadas().stream().filter(d -> d.id().equals(segmentoId)).findFirst().orElseThrow();
        assertThat(recargada.estado()).isEqualTo("Asignada");
        assertThat(recargada.idEntidadBeneficiaria()).isEqualTo(entidadId);
        org.junit.jupiter.api.Assertions.assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                () -> asignaciones.asignarDonacion(entidadId, segmentoId));
        org.mockito.Mockito.verify(publisher).publicarAsignacionAEntidad(org.mockito.ArgumentMatchers.any());
        org.mockito.Mockito.verify(publisher).publicarAvisoADonante(org.mockito.ArgumentMatchers.any());
    }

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
        donacion.agregarBien(new BienDonado("Arroz integral", new BigDecimal("3"), null, null,
                null, UnidadMedida.KG, subCategoria));
        Donacion persistida = donacionRepository.save(donacion);

        Donacion recuperada = donacionRepository.findById(persistida.getId()).orElseThrow();

        assertThat(recuperada.getIdDonante()).isEqualTo(donante.getId());
        assertThat(recuperada.getBienesDonados()).hasSize(2);
        assertThat(recuperada.getBienesDonados()).allSatisfy(bien ->
                assertThat(bien.getSubCategoria().getNombre()).isEqualTo("No perecederos"));

        List<DonacionSegmentada> segmentadas = donacionRepository.saveSegmentadas(
                recuperada,
                Segmentador.segmentarDonacion(recuperada)
        );
        DonacionSegmentada segmentadaRecuperada = donacionRepository
                .findSegmentadaById(segmentadas.getFirst().getId())
                .orElseThrow();

        assertThat(segmentadaRecuperada.getDonacion().getId()).isEqualTo(recuperada.getId());
        assertThat(segmentadaRecuperada.getIdDonante()).isEqualTo(donante.getId());
        assertThat(segmentadas).singleElement().satisfies(segmentada ->
                assertThat(segmentada.getCantidadTotal()).isEqualByComparingTo("8"));
        assertThat(segmentadaRecuperada.getBienesDonados()).hasSize(2);
        assertThat(segmentadaRecuperada.getSubCategoria().getNombre()).isEqualTo("No perecederos");
    }

    @Test
    void persisteNecesidadesDeAmbosTiposEnLaTablaNecesidad() {
        Categoria categoria = new Categoria("Higiene", false, false);
        SubCategoria subCategoria = categoria.agregarSubCategoria("Limpieza");
        categoriaRepository.save(categoria);

        EntidadBeneficiaria entidad = entidadBeneficiariaRepository.save(new EntidadBeneficiaria(
                "Fundacion Ayuda",
                new Direccion("Calle 1", "100", "CABA", "Buenos Aires"),
                new MedioContacto(TipoMedio.TELEFONO, "11111111")
        ));

        Necesidad recurrente = new Necesidad(
                TipoNecesidad.RECURRENTE, subCategoria, "Jabon", 10.0, Frecuencia.MENSUAL
        );
        Necesidad extraordinaria = new Necesidad(
                TipoNecesidad.EXTRAORDINARIA, subCategoria, "Alcohol en gel", 5.0, null
        );
        entidad.agregarNecesidadesRecurrentes(recurrente);
        entidad.agregarNecesidadesExtraordinarias(extraordinaria);

        necesidadRecurrenteRepository.save(recurrente);
        necesidadExtraordinariaRepository.save(extraordinaria);

        assertThat(necesidadRecurrenteRepository.findAll()).singleElement()
                .satisfies(necesidad -> assertThat(necesidad.getFrecuencia()).isEqualTo(Frecuencia.MENSUAL));
        assertThat(necesidadExtraordinariaRepository.findAll()).singleElement()
                .satisfies(necesidad -> assertThat(necesidad.getDescripcion()).isEqualTo("Alcohol en gel"));
    }
}
