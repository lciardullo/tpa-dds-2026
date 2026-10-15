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
@Import({EstadoLogisticaProcessor.class, DonacionRepositoryImp.class, DonanteRepositoryImp.class, CategoriaRepositoryImp.class})
class EstadosLogisticaIntegrationTest {
    @org.springframework.test.context.bean.override.mockito.MockitoBean ar.edu.utn.frba.service.eventos.NotificadorEstadosLogistica notificador;
    @Autowired DonacionRepository repository;
    @Autowired DonanteRepository donantes;
    @Autowired CategoriaRepositoryImp categorias;
    @Autowired EstadoLogisticaProcessor processor;
    @Autowired jakarta.persistence.EntityManager em;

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
}
