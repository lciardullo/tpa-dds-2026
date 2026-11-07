package ar.edu.utn.frba.ddsi.donaTrack.service;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.estadoDonaciones.Asignada;
import ar.edu.utn.frba.domain.estadoDonaciones.EnDeposito;
import ar.edu.utn.frba.domain.estadoDonaciones.EnTraslado;
import ar.edu.utn.frba.domain.estadoDonaciones.EntregaFallida;
import ar.edu.utn.frba.domain.estadoDonaciones.Entregada;
import ar.edu.utn.frba.domain.estadoDonaciones.ListaParaEntregar;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.service.donacionService.imp.DonacionServiceImp;
import ar.edu.utn.frba.service.categoria.CategoriaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import ar.edu.utn.frba.exceptions.BusinessException;

class DonacionServiceImpTest {

    @Test
    void listadoSegmentadoConservaIdEstadoYEntidadDuranteTraslado() {
        var repository = mock(DonacionRepository.class);
        var service = new DonacionServiceImp(repository, mock(EntidadBeneficiariaRepository.class),
                mock(CategoriaService.class), mock(DonanteRepository.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class));
        var segmentada = crearDonacionSegmentada(73L);
        var entidad = mock(ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria.class);
        when(entidad.getId()).thenReturn(9L);
        segmentada.asociarAEntidadBeneficiaria(entidad);
        segmentada.transicionarA(new Asignada(), null);
        segmentada.transicionarA(new ListaParaEntregar(), null);
        segmentada.transicionarA(new EnTraslado(), null);
        when(repository.obtenerDonacionesSegmentadas()).thenReturn(List.of(segmentada));
        var resultado = service.findSegmentadas().getFirst();
        org.junit.jupiter.api.Assertions.assertEquals(73L, resultado.id());
        org.junit.jupiter.api.Assertions.assertEquals(segmentada.getIdDonante(), resultado.idDonante());
        org.junit.jupiter.api.Assertions.assertEquals("En Traslado", resultado.estado());
        org.junit.jupiter.api.Assertions.assertEquals(9L, resultado.idEntidadBeneficiaria());
        org.junit.jupiter.api.Assertions.assertEquals(segmentada.getCantidadTotal(), resultado.bienDonado().cantidad());
    }

    @Test
    void noPermiteAsignarUnSegmentoConBienesVencidos() {
        var categoria = new Categoria("Alimentos", false, true).agregarSubCategoria("Conservas");
        var bien = new BienDonado("Conservas", java.math.BigDecimal.ONE, null,
                java.time.LocalDate.now().minusDays(1), null, UnidadMedida.UNIDAD, categoria);
        var donacion = new DonacionSegmentada(List.of(bien), crearDonacionSegmentada(74L).getDonacion());
        org.junit.jupiter.api.Assertions.assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                donacion::validarNoVencida);
    }

    @Test
    void deberiaMarcarDonacionComoEnDeposito() {
        DonacionRepository donacionRepository = mock(DonacionRepository.class);
        EntidadBeneficiariaRepository entidadBeneficiariaRepository = mock(EntidadBeneficiariaRepository.class);
        DonacionServiceImp service = new DonacionServiceImp(donacionRepository,
                entidadBeneficiariaRepository, mock(CategoriaService.class), mock(DonanteRepository.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class));

        DonacionSegmentada donacion = crearDonacionSegmentada(20L);
        var entidad = mock(ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria.class);
        donacion.asociarAEntidadBeneficiaria(entidad);
        donacion.setFechaAsignacion(new java.util.Date());
        donacion.setListaCandidatos(List.of(new ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion(entidad, java.math.BigDecimal.TEN)));
        donacion.transicionarA(new Asignada(), null);
        donacion.transicionarA(new ListaParaEntregar(), null);
        donacion.transicionarA(new EnTraslado(), null);
        donacion.transicionarA(new EntregaFallida(), null);

        when(donacionRepository.findSegmentadaParaActualizar(20L)).thenReturn(Optional.of(donacion));

        service.marcarEnDeposito(20L);

        assertInstanceOf(EnDeposito.class, donacion.getEstadoActual());
        org.junit.jupiter.api.Assertions.assertNull(donacion.getEntidadBeneficiaria());
        org.junit.jupiter.api.Assertions.assertNull(donacion.getFechaAsignacion());
        org.junit.jupiter.api.Assertions.assertTrue(donacion.getListaCandidatos().isEmpty());
        org.junit.jupiter.api.Assertions.assertFalse(donacion.isRankingGenerado());
        verify(donacionRepository).saveSegmentadaIndividual(donacion);
    }

    @Test
    void deberiaReplanificarConservandoLaAsignacionExistente() {
        DonacionRepository donacionRepository = mock(DonacionRepository.class);
        EntidadBeneficiariaRepository entidadBeneficiariaRepository = mock(EntidadBeneficiariaRepository.class);
        DonacionServiceImp service = new DonacionServiceImp(donacionRepository,
                entidadBeneficiariaRepository, mock(CategoriaService.class), mock(DonanteRepository.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class));

        DonacionSegmentada donacion = crearDonacionSegmentada(21L);
        donacion.transicionarA(new Asignada(), null);
        donacion.transicionarA(new ListaParaEntregar(), null);
        donacion.transicionarA(new EnTraslado(), null);
        donacion.transicionarA(new EntregaFallida(), null);
        when(donacionRepository.findSegmentadaParaActualizar(21L)).thenReturn(Optional.of(donacion));

        service.replanificar(21L);

        assertInstanceOf(Asignada.class, donacion.getEstadoActual());
        verify(donacionRepository).saveSegmentadaIndividual(donacion);
    }

    @Test
    void deberiaMarcarDonacionComoEntregada() {
        DonacionRepository donacionRepository = mock(DonacionRepository.class);
        EntidadBeneficiariaRepository entidadBeneficiariaRepository = mock(EntidadBeneficiariaRepository.class);
        DonacionServiceImp service = new DonacionServiceImp(donacionRepository,
                entidadBeneficiariaRepository, mock(CategoriaService.class), mock(DonanteRepository.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class));

        DonacionSegmentada donacion = crearDonacionSegmentada(22L);
        donacion.transicionarA(new Asignada(), null);
        donacion.transicionarA(new ListaParaEntregar(), null);
        donacion.transicionarA(new EnTraslado(), null);
        when(donacionRepository.findSegmentadaParaActualizar(22L)).thenReturn(Optional.of(donacion));

        service.marcarEntregada(22L);

        assertInstanceOf(Entregada.class, donacion.getEstadoActual());
        verify(donacionRepository).saveSegmentadaIndividual(donacion);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Entregada", "Vencida"})
    void unaDonacionEntregadaOVencidaRechazaCambiosSinAlterarSuHistorial(String estado) {
        DonacionRepository repository = mock(DonacionRepository.class);
        DonacionServiceImp service = new DonacionServiceImp(repository, mock(EntidadBeneficiariaRepository.class),
                mock(CategoriaService.class), mock(DonanteRepository.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class), org.mockito.Mockito.mock(ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class));
        DonacionSegmentada donacion = crearDonacionSegmentada(23L);
        if (estado.equals("Vencida")) {
            donacion.transicionarA(new ar.edu.utn.frba.domain.estadoDonaciones.Vencida(), null);
        } else {
            donacion.transicionarA(new Asignada(), null);
            donacion.transicionarA(new ListaParaEntregar(), null);
            donacion.transicionarA(new EnTraslado(), null);
            donacion.transicionarA(new Entregada(), null);
        }
        int historialAntes = donacion.getHistorialDeEstados().size();
        when(repository.findSegmentadaParaActualizar(23L)).thenReturn(Optional.of(donacion));

        List<java.util.function.Consumer<Long>> cambios = List.of(service::marcarListaParaEntregar,
                service::marcarEnTraslado, service::marcarEnDeposito, service::marcarEntregaFallida,
                service::replanificar, service::marcarEntregada);
        for (var cambio : cambios) {
            BusinessException error = assertThrows(BusinessException.class, () -> cambio.accept(23L));
            org.junit.jupiter.api.Assertions.assertTrue(error.getMessage().contains("desde " + estado));
            assertEquals(estado, donacion.getEstadoActual().getNombre());
            assertEquals(historialAntes, donacion.getHistorialDeEstados().size());
        }
        verify(repository, never()).saveSegmentadaIndividual(donacion);
    }

    private DonacionSegmentada crearDonacionSegmentada(Long id) {
        SubCategoria subCategoria = new Categoria("Vestimenta", false, false).agregarSubCategoria("Abrigo");
        BienDonado bienDonado = new BienDonado("Campera", 2.0, "foto", null, null, UnidadMedida.KG, subCategoria);
        Donante donante = new Donante("Juan Perez", new ar.edu.utn.frba.domain.medioContacto.MedioContacto(
                ar.edu.utn.frba.domain.enumeracion.TipoMedio.EMAIL, "juan@test.com"));
        donante.setId(UUID.randomUUID());
        Donacion donacion = new Donacion(donante, "Donacion de abrigo");
        donacion.setId(id);
        donacion.agregarBien(bienDonado);
        DonacionSegmentada segmentada = new DonacionSegmentada(List.of(bienDonado), donacion);
        segmentada.setId(id);
        return segmentada;
    }
}
