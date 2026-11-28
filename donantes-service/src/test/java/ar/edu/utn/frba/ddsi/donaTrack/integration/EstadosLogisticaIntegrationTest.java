package ar.edu.utn.frba.ddsi.donaTrack.integration;

import ar.edu.utn.frba.domain.donante.Donante;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.donacion.*;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import ar.edu.utn.frba.domain.estadoDonaciones.Asignada;
import ar.edu.utn.frba.event.EstadoDonacionEvent;
import ar.edu.utn.frba.repositories.donacion.Interface.DonacionRepository;
import ar.edu.utn.frba.repositories.donacion.imp.DonacionRepositoryImp;
import ar.edu.utn.frba.repositories.donante.imp.DonanteRepositoryImp;
import ar.edu.utn.frba.repositories.donante.Interface.DonanteRepository;
import ar.edu.utn.frba.repositories.categoria.CategoriaRepositoryImp;
import ar.edu.utn.frba.service.eventos.EstadoLogisticaProcessor;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.beans.factory.annotation.Autowired;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop", showSql = false)
@Import({ar.edu.utn.frba.service.eventos.IncentivosEntregaService.class, ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService.class, EstadoLogisticaProcessor.class, DonacionRepositoryImp.class, DonanteRepositoryImp.class, CategoriaRepositoryImp.class,
        ar.edu.utn.frba.repositories.entidadBeneficiaria.imp.EntidadBeneficiariaRepositoryImp.class})
class EstadosLogisticaIntegrationTest {
    @org.springframework.test.context.bean.override.mockito.MockitoBean ar.edu.utn.frba.domain.adapter.adapterIncentivos.IncentivosAdapter incentivos;
    @Autowired ar.edu.utn.frba.service.entidadService.imp.CoberturaNecesidadesService cobertura;
    @org.springframework.test.context.bean.override.mockito.MockitoBean ar.edu.utn.frba.service.eventos.NotificadorEstadosLogistica notificador;
    @Autowired DonacionRepository repository;
    @Autowired DonanteRepository donantes;
    @Autowired CategoriaRepositoryImp categorias;
    @Autowired EstadoLogisticaProcessor processor;
    @Autowired jakarta.persistence.EntityManager em;
    @Autowired ar.edu.utn.frba.repositories.entidadBeneficiaria.Interface.EntidadBeneficiariaRepository entidades;

    Long segmento() {
        var donante = donantes.save(new Donante("Prueba", new MedioContacto(TipoMedio.EMAIL, "prueba@example.invalid")));
        var categoria = new Categoria("Ropa", false, false);
        var sub = categoria.agregarSubCategoria("Abrigos"); categorias.save(categoria);
        var donacion = new Donacion(donante, "Prueba estados");
        donacion.agregarBien(new BienDonado("Abrigos", BigDecimal.ONE, null, null, null, UnidadMedida.UNIDAD, sub));
        donacion = repository.save(donacion);
        var segmento = repository.saveSegmentadas(donacion, Segmentador.segmentarDonacion(donacion)).getFirst();
        segmento.transicionarA(new Asignada(), null); repository.saveSegmentadaIndividual(segmento);
        em.flush(); em.clear(); return segmento.getId();
    }
    EstadoDonacionEvent evento(Long id, long version, String estado) {
        return new EstadoDonacionEvent(UUID.randomUUID().toString(), id, version, estado, Instant.now());
    }

    @Test void duplicadosYAtrasadosNoRepitenHistorialNiReviertenUnaEntrega() {
        Long id = segmento();
        var lista = evento(id, 1, "Lista Para Entregar");
        processor.procesar(lista); processor.procesar(lista);
        processor.procesar(evento(id, 2, "En Traslado"));
        var entregada = evento(id, 3, "Entregada"); processor.procesar(entregada);
        processor.procesar(lista); processor.procesar(entregada);
        em.flush(); em.clear();
        var guardada = repository.findSegmentadaById(id).orElseThrow();
        assertEquals("Entregada", guardada.getEstadoActual().getNombre());
        assertEquals(3L, guardada.getUltimaVersionLogistica());
        assertEquals(5, guardada.getHistorialDeEstados().size());
    }

    @Test void rechazaUnSaltoDeEstadoSinAdelantarLaVersion() {
        Long id = segmento();
        assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class, () -> processor.procesar(evento(id, 3, "Entregada")));
        em.flush(); em.clear();
        var guardada = repository.findSegmentadaById(id).orElseThrow();
        assertEquals("Asignada", guardada.getEstadoActual().getNombre());
        assertNull(guardada.getUltimaVersionLogistica());
    }

    @Test void conservaLaEntidadAlReplanificarYAdmiteOtroCicloDeEntrega() {
        Long id = segmento();
        String[] estados = {"Lista Para Entregar", "En Traslado", "Entrega Fallida", "Asignada", "Lista Para Entregar", "En Traslado", "Entregada"};
        for (int i = 0; i < estados.length; i++) processor.procesar(evento(id, i + 1, estados[i]));
        em.flush(); em.clear();
        assertEquals("Entregada", repository.findSegmentadaById(id).orElseThrow().getEstadoActual().getNombre());
        assertEquals(7L, repository.findSegmentadaById(id).orElseThrow().getUltimaVersionLogistica());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"En Depósito", "Asignada", "Entregada"})
    void revisionPersistidaAdmiteLasTresResolucionesYSuNuevoCiclo(String resolucion) {
            Long id = segmento();
            var entidad = new ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria("Entidad",
                    new ar.edu.utn.frba.domain.direccion.Direccion("Calle", "1", "Ciudad", "Provincia"),
                    new MedioContacto(TipoMedio.TELEFONO, "11111111"));
            em.persist(entidad);
            var segmento = repository.findSegmentadaById(id).orElseThrow();
            segmento.asociarAEntidadBeneficiaria(entidad);
            var fechaAsignacion = new java.util.Date();
            segmento.setFechaAsignacion(fechaAsignacion);
            segmento.setListaCandidatos(java.util.List.of(new ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion(entidad, BigDecimal.TEN)));
            repository.saveSegmentadaIndividual(segmento);
            em.flush(); em.clear();
            String[] estados = {"Lista Para Entregar", "En Traslado", "Entregada", "En Revisión", resolucion};
            for (int i = 0; i < estados.length; i++) {
                processor.procesar(evento(id, i + 1, estados[i]));
                em.flush(); em.clear();
            }
            var guardada = repository.findSegmentadaById(id).orElseThrow();
            assertEquals(resolucion, guardada.getEstadoActual().getNombre());
            if ("En Depósito".equals(resolucion)) {
                assertNull(guardada.getEntidadBeneficiaria());
                assertNull(guardada.getFechaAsignacion());
                assertTrue(guardada.getListaCandidatos().isEmpty());
                assertFalse(guardada.isRankingGenerado());
                assertTrue(guardada.getHistorialDeEstados().stream().anyMatch(h -> "En Revisión".equals(h.getEstadoDonacion().getNombre())));
                var destino = entidades.findById(entidad.getId()).orElseThrow();
                guardada.setListaCandidatos(java.util.List.of(new ar.edu.utn.frba.domain.asignacion.ResultadoAsignacion(destino, BigDecimal.TEN)));
                repository.saveSegmentadaIndividual(guardada);
                em.flush(); em.clear();
                var asignaciones = new ar.edu.utn.frba.service.entidadService.imp.EntidadBeneficiariaServiceImp(
                        entidades, repository, donantes,
                        org.mockito.Mockito.mock(ar.edu.utn.frba.event.DonacionAsignadaPublisher.class),
                        cobertura);
                var destinoActual = entidades.findById(entidad.getId()).orElseThrow();
                var segmentoActual = repository.findSegmentadaById(id).orElseThrow();
                destinoActual.agregarNecesidadesExtraordinarias(new ar.edu.utn.frba.domain.entidad.Necesidad(
                        ar.edu.utn.frba.domain.enumeracion.TipoNecesidad.EXTRAORDINARIA, segmentoActual.getSubCategoria(), "Reasignación", 10.0, null));
                entidades.save(destinoActual);
                em.flush();
                asignaciones.asignarDonacion(entidad.getId(), id);
                em.flush(); em.clear();
                var reasignada = repository.findSegmentadaById(id).orElseThrow();
                assertEquals("Asignada", reasignada.getEstadoActual().getNombre());
                assertEquals(entidad.getId(), reasignada.getEntidadBeneficiaria().getId());
                assertNotNull(reasignada.getFechaAsignacion());
            } else {
                assertEquals(entidad.getId(), guardada.getEntidadBeneficiaria().getId());
                assertEquals(fechaAsignacion.getTime(), guardada.getFechaAsignacion().getTime());
                assertTrue(guardada.isRankingGenerado());
                assertEquals(1, guardada.getListaCandidatos().size());
            }
            if ("Asignada".equals(resolucion)) {
                processor.procesar(evento(id, 6, "Lista Para Entregar"));
                em.flush(); em.clear();
                processor.procesar(evento(id, 7, "En Traslado"));
                em.flush(); em.clear();
                processor.procesar(evento(id, 8, "Entregada"));
                em.flush(); em.clear();
                assertEquals("Entregada", repository.findSegmentadaById(id).orElseThrow().getEstadoActual().getNombre());
            }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(doubles = {1, 5})
    void recepcionActualizaCoberturaSinDuplicadosYLaRevisionRevierteElSaldo(double requerida) {
        Long id = segmento();
        var segmento = repository.findSegmentadaById(id).orElseThrow();
        var entidad = new ar.edu.utn.frba.domain.entidad.EntidadBeneficiaria("Comedor",
                new ar.edu.utn.frba.domain.direccion.Direccion("Calle", "1", "Ciudad", "Provincia"),
                new MedioContacto(TipoMedio.TELEFONO, "11111111"));
        var necesidad = new ar.edu.utn.frba.domain.entidad.Necesidad(
                ar.edu.utn.frba.domain.enumeracion.TipoNecesidad.EXTRAORDINARIA,
                segmento.getSubCategoria(), "Abrigos", requerida, null);
        entidad.agregarNecesidadesExtraordinarias(necesidad);
        entidades.save(entidad);
        segmento.asociarAEntidadBeneficiaria(entidad);
        em.flush();
        assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                () -> cobertura.seleccionar(necesidad.getId(), entidad.getId() + 1, segmento.getSubCategoria().getId()));
        segmento.setNecesidad(cobertura.seleccionar(necesidad.getId(), entidad.getId(), segmento.getSubCategoria().getId()));
        repository.saveSegmentadaIndividual(segmento);
        em.flush(); em.clear();

        processor.procesar(evento(id, 1, "Lista Para Entregar"));
        processor.procesar(evento(id, 2, "En Traslado"));
        var recibida = evento(id, 3, "Entregada");
        processor.procesar(recibida);
        processor.procesar(recibida);
        em.flush(); em.clear();
        var cubierta = repository.findSegmentadaById(id).orElseThrow().getNecesidad();
        assertEquals(1.0, cubierta.getCantRecibida());
        assertEquals(Math.max(0, requerida - 1), cubierta.getCantPendiente());
        assertEquals(100 / requerida, cubierta.getPorcentajeCubierto());
        assertEquals(requerida == 1, cubierta.estaSatisfecha());
        if (requerida == 1) assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                () -> cobertura.seleccionar(cubierta.getId(), entidad.getId(), cubierta.getSubCategoria().getId()));

        processor.procesar(evento(id, 4, "En Revisión"));
        em.flush(); em.clear();
        assertEquals(requerida, repository.findSegmentadaById(id).orElseThrow().getNecesidad().getCantPendiente());
        processor.procesar(evento(id, 5, "Entregada"));
        em.flush(); em.clear();
        assertEquals(1.0, repository.findSegmentadaById(id).orElseThrow().getNecesidad().getCantRecibida());
        org.mockito.Mockito.verify(incentivos, org.mockito.Mockito.times(1)).procesarDonacion(org.mockito.ArgumentMatchers.eq(id),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq(entidad.getId()), org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.eq(1), org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq("RECIBIDA_EXITOSAMENTE"),
                org.mockito.ArgumentMatchers.any());
    }
}
