package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.direccion.Direccion;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.Segmentador;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria;
import ar.edu.utn.frba.domain.entidad.Necesidad;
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
import ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.EntidadBeneficiariaRepositoryImp;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.NecesidadJpaRepository;
import ar.edu.utn.frba.dtos.donacion.BienDonadoRequest;
import ar.edu.utn.frba.dtos.donacion.DonacionCreateRequest;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import ar.edu.utn.frba.service.donacionService.imp.DonacionServiceImp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Import({ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class, ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class,
        DonanteRepositoryImp.class,
        CategoriaRepositoryImp.class,
        DonacionRepositoryImp.class,
        EntidadBeneficiariaRepositoryImp.class,
        CategoriaService.class,
        DonacionServiceImp.class
})
class PersistenciaDonacionesIntegrationTest {
    @org.springframework.test.context.bean.override.mockito.MockitoBean ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter incentivos;
    @Autowired ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService cobertura;

    @Autowired
    private DonanteRepository donanteRepository;
    @Autowired
    private CategoriaRepositoryImp categoriaRepository;
    @Autowired
    private DonacionRepository donacionRepository;
    @Autowired
    private EntidadBeneficiariaRepository entidadBeneficiariaRepository;
    @Autowired
    private DonacionServiceImp donaciones;

    @Autowired
    private jakarta.persistence.EntityManager entityManager;

    @Autowired
    private NecesidadJpaRepository necesidades;

    @Test
    void bajaSoloLaNecesidadPropiaYConservaLaDonacionVinculada() {
        var categoria = new Categoria("Alimentos", false, false);
        var subcategoria = categoria.agregarSubCategoria("Arroz");
        categoriaRepository.save(categoria);
        var entidad = new EntidadBeneficiaria("Comedor", new Direccion("Prueba", "1", "CABA", "Buenos Aires"),
                new MedioContacto(TipoMedio.TELEFONO, "1100000000"));
        var necesidad = new Necesidad(TipoNecesidad.EXTRAORDINARIA, subcategoria, "Arroz para el comedor", 5.0, null);
        entidad.agregarNecesidadesExtraordinarias(necesidad);
        entidadBeneficiariaRepository.save(entidad);
        var donante = donanteRepository.save(new Donante("Donante", new MedioContacto(TipoMedio.EMAIL, "baja@example.invalid")));
        var donacion = new Donacion(donante, "Donación para el comedor");
        donacion.agregarBien(new BienDonado("Arroz", BigDecimal.ONE, null, null, null, UnidadMedida.KG, subcategoria));
        donacion = donacionRepository.save(donacion);
        var segmento = donacionRepository.saveSegmentadas(donacion, Segmentador.segmentarDonacion(donacion)).getFirst();
        segmento.setNecesidad(necesidad);
        donacionRepository.saveSegmentadaIndividual(segmento);
        entityManager.flush();
        entityManager.clear();

        assertThat(cobertura.darDeBaja(entidad.getId() + 1, necesidad.getId())).isFalse();
        assertThat(cobertura.darDeBaja(entidad.getId(), necesidad.getId())).isTrue();
        assertThat(cobertura.darDeBaja(entidad.getId(), necesidad.getId())).isTrue();
        entityManager.flush();
        entityManager.clear();

        assertThat(necesidades.findByTipoNecesidadAndFechaBajaIsNull("EXTRAORDINARIA")).isEmpty();
        assertThat(entidadBeneficiariaRepository.findById(entidad.getId()).orElseThrow().getNecesidadesActivas()).isEmpty();
        assertThatThrownBy(() -> cobertura.seleccionar(necesidad.getId(), entidad.getId(), subcategoria.getId()))
                .isInstanceOf(ar.edu.utn.frba.exceptions.BusinessException.class);
        var recargado = donacionRepository.findSegmentadaById(segmento.getId()).orElseThrow();
        assertThat(recargado.getNecesidad().getId()).isEqualTo(necesidad.getId());
    }

    @Test
    void rechazaUnLoteConUnBienVencidoSinGuardarDonacionNiSegmentosParciales() {
        var donante = donanteRepository.save(new Donante("Prueba", new MedioContacto(TipoMedio.EMAIL, "prueba@example.invalid")));
        var categoria = new Categoria("Alimentos perecederos", false, true);
        var sub = categoria.agregarSubCategoria("Conservas"); categoriaRepository.save(categoria);
        var hoy = ar.edu.utn.frba.domain.entidad.Necesidad.hoy();
        var pedido = new DonacionCreateRequest(donante.getId(), "Lote", List.of(
                new BienDonadoRequest("Conserva vigente", BigDecimal.ONE, null, hoy, null, UnidadMedida.UNIDAD,
                        sub.getId(), BigDecimal.ONE, BigDecimal.ONE),
                new BienDonadoRequest("Conserva vencida", BigDecimal.ONE, null, hoy.minusDays(1), null, UnidadMedida.UNIDAD,
                        sub.getId(), BigDecimal.ONE, BigDecimal.ONE)));
        org.junit.jupiter.api.Assertions.assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class, () -> donaciones.create(pedido));
        entityManager.flush(); entityManager.clear();
        assertThat(donacionRepository.findAll()).isEmpty();
        assertThat(donacionRepository.obtenerDonacionesSegmentadas()).isEmpty();
    }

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
                donanteRepository, cobertura, org.mockito.Mockito.mock(ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class));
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
                entidadBeneficiariaRepository, donacionRepository, donanteRepository, publisher, cobertura);
        asignaciones.asignarDonacion(entidadId, segmentoId);
        entityManager.flush();
        entityManager.clear();

        var listado = new ar.edu.utn.frba.service.donacionService.imp.DonacionServiceImp(donacionRepository,
                entidadBeneficiariaRepository, org.mockito.Mockito.mock(ar.edu.utn.frba.service.categoria.CategoriaService.class), donanteRepository, cobertura, org.mockito.Mockito.mock(ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class));
        var recargada = listado.findSegmentadas().stream().filter(d -> d.id().equals(segmentoId)).findFirst().orElseThrow();
        assertThat(recargada.estado()).isEqualTo("Asignada");
        assertThat(recargada.idEntidadBeneficiaria()).isEqualTo(entidadId);
        org.junit.jupiter.api.Assertions.assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                () -> asignaciones.asignarDonacion(entidadId, segmentoId));
        org.mockito.Mockito.verify(publisher).publicarAsignacionAEntidad(org.mockito.ArgumentMatchers.any());
        org.mockito.Mockito.verify(publisher).publicarAvisoADonante(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void registrarDonacionAgrupaBienesCompatiblesYDejaLosSegmentosEnDepositoAlRecargar() {
        Donante donante = new Donante("Ana", new MedioContacto(TipoMedio.EMAIL, "ana@example.com"));
        donante.setDireccion(new Direccion("Siempre Viva", "123", "CABA", "Buenos Aires"));
        donante = donanteRepository.save(donante);

        Categoria categoria = new Categoria("Alimentos", false, false);
        SubCategoria subCategoria = categoria.agregarSubCategoria("No perecederos");
        categoriaRepository.save(categoria);

        String foto = "/imagenes/" + java.util.UUID.randomUUID() + ".jpg";
        var resultado = donaciones.create(new DonacionCreateRequest(donante.getId(), "Donación mensual", List.of(
                new BienDonadoRequest("Arroz", new BigDecimal("5"), foto, null, null,
                        UnidadMedida.KG, subCategoria.getId(), BigDecimal.ONE, BigDecimal.ONE),
                new BienDonadoRequest("Arroz integral", new BigDecimal("3"), null, null, null,
                        UnidadMedida.KG, subCategoria.getId(), BigDecimal.ONE, BigDecimal.ONE),
                new BienDonadoRequest("Paquete de arroz", BigDecimal.ONE, null, null, null,
                        UnidadMedida.UNIDAD, subCategoria.getId(), BigDecimal.ONE, BigDecimal.ONE))));
        entityManager.flush();
        entityManager.clear();

        assertThat(resultado).hasSize(2);
        var idDonante = donante.getId();
        var segmentos = resultado.stream().map(r -> donacionRepository.findSegmentadaById(r.id()).orElseThrow()).toList();
        assertThat(segmentos).allSatisfy(segmento -> {
            assertThat(segmento.getIdDonante()).isEqualTo(idDonante);
            assertThat(segmento.getEstadoActual().getNombre()).isEqualTo("En Depósito");
            assertThat(segmento.getHistorialDeEstados()).hasSize(1);
            assertThat(segmento.getEntidadBeneficiaria()).isNull();
        });
        var kilos = segmentos.stream().filter(s -> s.getBienRepresentativo().getUnidad() == UnidadMedida.KG)
                .findFirst().orElseThrow();
        assertThat(kilos.getCantidadTotal()).isEqualByComparingTo("8");
        assertThat(kilos.getBienesDonados()).hasSize(2);
        assertThat(kilos.getBienesDonados()).extracting(BienDonado::getFotoUrl).contains(foto);
        var unidades = segmentos.stream().filter(s -> s.getBienRepresentativo().getUnidad() == UnidadMedida.UNIDAD)
                .findFirst().orElseThrow();
        assertThat(unidades.getCantidadTotal()).isEqualByComparingTo("1");
        assertThat(unidades.getId()).isNotEqualTo(kilos.getId());
        assertThat(unidades.getIdDonacion()).isEqualTo(kilos.getIdDonacion());
    }

}
