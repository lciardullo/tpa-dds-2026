package ar.edu.utn.frba.event;

import ar.edu.utn.frba.domain.enumeracion.*;
import ar.edu.utn.frba.domain.insignia.Insignia;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.mision.MisionDonacionesExitosas;
import ar.edu.utn.frba.repository.imp.DonanteJpaRepository;
import ar.edu.utn.frba.repository.imp.MisionJpaRepository;
import ar.edu.utn.frba.repository.imp.PublicacionInsigniaRepository;
import ar.edu.utn.frba.service.Donante.imp.DonanteServiceImpl;
import ar.edu.utn.frba.service.eventos.IncentivosEventProcessor;
import ar.edu.utn.frba.service.metrica.imp.MetricaServiceImp;
import ar.edu.utn.frba.service.mision.imp.MisionServiceImp;
import ar.edu.utn.frba.service.publicacion.PublicacionAutomaticaService;
import ar.edu.utn.frba.service.publicacion.PublicacionInsigniaDispatcher;
import ar.edu.utn.frba.service.publicacion.PublicacionInsigniaService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.web.client.RestClientException;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.test.database.replace=NONE",
        "spring.datasource.url=jdbc:h2:mem:entregas_incentivos;DB_CLOSE_DELAY=-1;OPTIMIZE_IN_LIST=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password="}, showSql = false)
@Import({IncentivosEventProcessor.class, DonanteServiceImpl.class, MetricaServiceImp.class,
        MisionServiceImp.class, PublicacionAutomaticaService.class})
class EntregaExitosaIntegrationTest {
    @Autowired IncentivosEventProcessor processor;
    @Autowired DonanteJpaRepository donantes;
    @Autowired MisionJpaRepository misiones;
    @Autowired MetricaServiceImp metricas;
    @Autowired MisionServiceImp servicioMisiones;
    @Autowired PublicacionInsigniaRepository publicaciones;
    @Autowired EntityManager em;
    @MockitoBean IncentivoPublisher avisos;

    private IncentivosEvent evento(UUID donante, long segmento, String estado, LocalDateTime fecha) {
        return new IncentivosEvent(UUID.randomUUID(), 1, "DONACION", donante, "Donante de prueba",
                "PERSONA_HUMANA", new MedioContacto(TipoMedio.EMAIL, "prueba@example.invalid"),
                segmento, segmento, "Alimentos", 1, BigDecimal.ONE, estado, fecha);
    }

    private MisionDonacionesExitosas crearMision() {
        var mision = new MisionDonacionesExitosas();
        mision.setNombre("Primer destino"); mision.setCategoria(CategoriaDonante.COLABORADOR);
        mision.setObjetivo(1); mision.setActiva(true);
        var insignia = new Insignia(); insignia.setNombre("Primera entrega"); mision.setInsignia(insignia);
        return misiones.saveAndFlush(mision);
    }

    @Test void entregaCompletaMisionUnaVezYElHistorialCuentaRecepcionesPorMesYDonante() {
        crearMision();
        UUID id = UUID.randomUUID();
        var mes = YearMonth.now(ZoneId.of("America/Argentina/Buenos_Aires"));
        var anterior = mes.minusMonths(1).atDay(10).atStartOfDay();
        processor.procesar(evento(id, 70, "REGISTRADA", anterior));
        assertEquals(0, donantes.findByDonanteId(id).orElseThrow().getTotalDonacionesHistoricas());
        assertEquals(0, publicaciones.count());

        var recibida = evento(id, 70, "RECIBIDA_EXITOSAMENTE", anterior);
        processor.procesar(recibida); processor.procesar(recibida);
        processor.procesar(evento(id, 71, "RECIBIDA_EXITOSAMENTE", mes.atDay(1).atStartOfDay()));
        em.flush(); em.clear();
        var perfil = donantes.findByDonanteId(id).orElseThrow();
        assertEquals(2, perfil.getTotalDonacionesHistoricas());
        assertEquals(1, perfil.getInsigniasObtenidas().size());
        assertEquals(1, publicaciones.count());
        assertEquals(EstadoPublicacion.PENDIENTE, publicaciones.findAll().getFirst().getEstado());
        assertEquals(CategoriaDonante.SOSTENEDOR, perfil.getCategoriaActual());
        verify(avisos, times(1)).publicarMisionCumplida(any());
        var historial = metricas.historial(id);
        assertEquals(6, historial.size());
        assertEquals(1, historial.get(4).cantidad());
        assertEquals(1, historial.get(5).cantidad());
        assertTrue(metricas.historial(UUID.randomUUID()).stream().allMatch(m -> m.cantidad() == 0));
    }

    @Test void completarManualmenteEncolaLaInsigniaYLaPublicacionSeReintenta() {
        var mision = crearMision();
        String rutaImagen = "/imagenes/01234567-89ab-cdef-0123-456789abcdef.png";
        mision.getInsignia().setImagenBaseUrl(rutaImagen);
        UUID id = UUID.randomUUID();
        processor.procesar(evento(id, 72, "REGISTRADA", LocalDateTime.now()));
        servicioMisiones.completarMisionDeUnDonante(id, mision.getId());

        var publicador = mock(PublicacionInsigniaService.class);
        doThrow(new RestClientException("n8n temporalmente no disponible")).doNothing()
                .when(publicador).publicarInsignia("Donante de prueba", "Primera entrega", rutaImagen);
        var dispatcher = new PublicacionInsigniaDispatcher(publicaciones, publicador);
        dispatcher.despachar();

        var publicacion = publicaciones.findAll().getFirst();
        assertEquals(EstadoPublicacion.PENDIENTE, publicacion.getEstado());
        assertTrue(publicacion.getProximoIntento().isAfter(Instant.now()));
        dispatcher.despachar();
        verify(publicador).publicarInsignia("Donante de prueba", "Primera entrega", rutaImagen);

        publicacion.setProximoIntento(Instant.now().minusSeconds(1));
        dispatcher.despachar();
        dispatcher.despachar();
        assertEquals(EstadoPublicacion.PUBLICADA, publicacion.getEstado());
        verify(publicador, times(2)).publicarInsignia("Donante de prueba", "Primera entrega", rutaImagen);
    }
}
