package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.donacion.*;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.enumeracion.*;
import ar.edu.utn.frba.domain.estadoDonaciones.EstadoDonacion;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.exceptions.*;
import ar.edu.utn.frba.repositories.categoria.CategoriaRepositoryImp;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donacion.imp.DonacionRepositoryImp;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.donante.imp.DonanteRepositoryImp;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import ar.edu.utn.frba.service.donacionService.imp.DonacionServiceImp;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
@Import({DonacionRepositoryImp.class, DonanteRepositoryImp.class, CategoriaRepositoryImp.class})
class VencimientoDonacionesIntegrationTest {
    @Autowired DonacionRepository repository;
    @Autowired DonanteRepository donantes;
    @Autowired CategoriaRepositoryImp categorias;
    @Autowired EntityManager em;
    DonacionServiceImp service;
    @BeforeEach void iniciar() {
        service = new DonacionServiceImp(repository, mock(EntidadBeneficiariaRepository.class), mock(CategoriaService.class), donantes, org.mockito.Mockito.mock(ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class));
    }
    List<DonacionSegmentada> segmentos(LocalDate... fechas) {
        var donante = donantes.save(new Donante("Prueba vencimiento", new MedioContacto(TipoMedio.EMAIL, "prueba@example.invalid")));
        var categoria = new Categoria("Alimentos " + UUID.randomUUID(), false, fechas[0] != null);
        var sub = categoria.agregarSubCategoria("Conservas"); categorias.save(categoria);
        var donacion = new Donacion(donante, "Vencimiento por segmento");
        for (var fecha : fechas) donacion.agregarBien(new BienDonado("Conserva", BigDecimal.ONE, null, fecha, null, UnidadMedida.UNIDAD, sub));
        donacion = repository.save(donacion);
        var segmentos = repository.saveSegmentadas(donacion, Segmentador.segmentarDonacion(donacion));
        em.flush(); em.clear(); return segmentos;
    }
    @Test void persisteSoloElSegmentoVencidoYNoDuplicaElHistorialAlRepetir() {
        var segmentos = segmentos(LocalDate.now().minusDays(1), LocalDate.now().plusDays(10));
        Long vencido = segmentos.stream().filter(s -> s.getBienRepresentativo().getFechaVencimiento().isBefore(LocalDate.now())).findFirst().orElseThrow().getId();
        Long vigente = segmentos.stream().filter(s -> !s.getId().equals(vencido)).findFirst().orElseThrow().getId();
        service.marcarVencida(vencido); em.flush(); em.clear();
        service.marcarVencida(vencido); em.flush(); em.clear();
        var guardada = repository.findSegmentadaParaActualizar(vencido).orElseThrow();
        assertEquals("Vencida", guardada.getEstadoActual().getNombre());
        assertEquals(2, guardada.getHistorialDeEstados().size());
        assertEquals(LocalDate.now().minusDays(1), guardada.getBienRepresentativo().getFechaVencimiento());
        assertEquals("En Depósito", repository.findSegmentadaParaActualizar(vigente).orElseThrow().getEstadoActual().getNombre());
        assertEquals(2, repository.findById(guardada.getIdDonacion()).orElseThrow().getBienesDonados().size());
    }

    @Test void persisteLaFotoDelBienSinModificarSuEstado() {
        var segmento = segmentos(LocalDate.now().plusDays(1)).getFirst();
        String foto = "/imagenes/" + UUID.randomUUID() + ".jpg";
        service.actualizarFoto(segmento.getId(), foto); em.flush(); em.clear();
        var recuperado = repository.findSegmentadaParaActualizar(segmento.getId()).orElseThrow();
        assertEquals(foto, recuperado.getBienRepresentativo().getFotoUrl());
        assertEquals("En Depósito", recuperado.getEstadoActual().getNombre());
        assertEquals(foto, repository.findById(recuperado.getIdDonacion()).orElseThrow().getBienesDonados().getFirst().getFotoUrl());
    }
    @ParameterizedTest @ValueSource(ints = {0, 1, 30})
    void rechazaFechasQueTodaviaNoVencieron(int dias) {
        Long id = segmentos(LocalDate.now().plusDays(dias)).getFirst().getId();
        assertThrows(BusinessException.class, () -> service.marcarVencida(id));
        em.flush(); em.clear();
        assertEquals("En Depósito", repository.findSegmentadaParaActualizar(id).orElseThrow().getEstadoActual().getNombre());
    }
    @Test void rechazaBienesSinVencimiento() {
        Long id = segmentos((LocalDate) null).getFirst().getId();
        assertThrows(BusinessException.class, () -> service.marcarVencida(id));
    }
    @ParameterizedTest @ValueSource(strings = {"Asignada", "Lista Para Entregar", "En Traslado", "Entregada", "Entrega Fallida"})
    void noModificaSegmentosQueYaSalieronDelDeposito(String estado) {
        Long id = segmentos(LocalDate.now().minusDays(1)).getFirst().getId();
        var segmento = repository.findSegmentadaParaActualizar(id).orElseThrow();
        for (var siguiente : List.of("Asignada", "Lista Para Entregar", "En Traslado", estado)) {
            if (!segmento.getEstadoActual().getNombre().equals(siguiente)) segmento.transicionarA(EstadoDonacion.desdeNombre(siguiente), null);
            if (siguiente.equals(estado)) break;
        }
        repository.saveSegmentadaIndividual(segmento); em.flush(); em.clear();
        assertThrows(BusinessException.class, () -> service.marcarVencida(id));
        em.flush(); em.clear();
        assertEquals(estado, repository.findSegmentadaParaActualizar(id).orElseThrow().getEstadoActual().getNombre());
    }
    @Test void segmentoInexistenteNoMarcaOtraDonacion() {
        assertThrows(ResourceNotFoundException.class, () -> service.marcarVencida(Long.MAX_VALUE));
    }
}
