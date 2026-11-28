package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.Donante;
import ar.edu.utn.frba.domain.DonacionProcesada;
import ar.edu.utn.frba.domain.enumeracion.*;
import ar.edu.utn.frba.dto.request.*;
import ar.edu.utn.frba.repository.imp.*;
import ar.edu.utn.frba.service.mision.imp.MisionCatalogoServiceImp;
import ar.edu.utn.frba.exceptions.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

// H2 2.4 puede retener una sesión de DDL cerrada al optimizar el CHECK IN del discriminador.
@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.test.database.replace=NONE",
        "spring.datasource.url=jdbc:h2:mem:catalogo_misiones;DB_CLOSE_DELAY=-1;OPTIMIZE_IN_LIST=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa", "spring.datasource.password="}, showSql = false)
@Import(MisionCatalogoServiceImp.class)
class MisionesCatalogoIntegrationTest {
    @Autowired MisionCatalogoServiceImp servicio;
    @Autowired MisionJpaRepository misiones;
    @Autowired DonanteJpaRepository donantes;
    @Autowired ProgresoMisionJpaRepository progresos;
    @Autowired EntityManager em;
    @Autowired ar.edu.utn.frba.repository.MetricaPeriodoDonanteRepository metricas;

    Donante donante() {
        var d = new Donante(); d.setDonanteId(UUID.randomUUID()); d.setNombre("Donante de prueba");
        d.setCategoriaActual(CategoriaDonante.COLABORADOR); d.setTipoDonante(TipoDonante.PERSONA_HUMANA);
        d.setImpactoAcumulado(BigDecimal.ZERO); return donantes.saveAndFlush(d);
    }
    MisionCreateRequest request(TipoMision tipo, String foto) {
        return new MisionCreateRequest(tipo.name(), "Tres aportes", "Descripción", "COLABORADOR", 1, 3, true,
                new InsigniaCreateRequest("Aportes", "Insignia", foto));
    }

    @ParameterizedTest @EnumSource(TipoMision.class)
    void creaCadaTipoConImagenYAsignaElObjetivoAExistentes(TipoMision tipo) {
        donante(); donante();
        String foto = "/imagenes/" + UUID.randomUUID() + ".png";
        var creada = servicio.crearMision(request(tipo, foto)); em.flush(); em.clear();
        var guardada = servicio.obtenerMisiones().getFirst();
        assertEquals(tipo.name(), guardada.tipo()); assertEquals(3, guardada.objetivo());
        assertEquals(foto, guardada.insignia().imagenBaseUrl);
        assertEquals(2, progresos.count());
        assertTrue(progresos.findAll().stream().allMatch(p -> p.getMision().getId().equals(creada.id())
                && p.getObjetivo() == 3 && p.getValorActual() == 0 && p.getEstado() == EstadoProgresoMision.BLOQUEADA));
    }

    @Test void cambiarImagenPersisteEnLaInsigniaYEliminarConservaLogrosEHistorial() {
        var donante = donante();
        var creada = servicio.crearMision(request(TipoMision.DONACIONES_EXITOSAS, null)); em.flush(); em.clear();
        String nueva = "/imagenes/" + UUID.randomUUID() + ".jpg";
        servicio.actualizarImagen(creada.id(), nueva); em.flush(); em.clear();
        assertEquals(nueva, servicio.obtenerMisiones().getFirst().insignia().imagenBaseUrl);
        var perfil = donantes.findById(donante.getId()).orElseThrow();
        perfil.getProgresosMisiones().getFirst().completar(); perfil.verificarMisionesCompletadas(); perfil.recalcularCategoria();
        em.flush(); em.clear();
        servicio.eliminarMision(creada.id()); servicio.eliminarMision(creada.id()); em.flush(); em.clear();
        assertTrue(servicio.obtenerMisiones().isEmpty());
        assertTrue(misiones.findById(creada.id()).orElseThrow().isEliminada());
        assertFalse(misiones.findById(creada.id()).orElseThrow().getActiva());
        assertEquals(1, progresos.count());
        var conservado = donantes.findById(donante.getId()).orElseThrow();
        assertEquals(1, conservado.getInsigniasObtenidas().size());
        assertEquals(1, conservado.getTotalMisionesCumplidas());
        assertThrows(ResourceNotFoundException.class, () -> servicio.actualizarImagen(creada.id(), nueva));
    }

    @Test void unaMisionEliminadaNoSigueAvanzandoConNuevasDonaciones() {
        var donante = donante(); var creada = servicio.crearMision(request(TipoMision.DONACIONES_EXITOSAS, null));
        servicio.eliminarMision(creada.id()); em.flush(); em.clear();
        var perfil = donantes.findById(donante.getId()).orElseThrow();
        var donacion = new DonacionProcesada(); donacion.setDonanteId(perfil.getDonanteId());
        donacion.setEstado(EstadoDonacion.RECIBIDA_EXITOSAMENTE); donacion.setValorEstimado(BigDecimal.ZERO);
        donacion.setFechaDonacion(LocalDateTime.now()); donacion.setCantidadBienes(5);
        perfil.actualizarAnalitica(donacion);
        assertEquals(0, perfil.getProgresosMisiones().getFirst().getValorActual());
        assertNull(perfil.obtenerMisionActual());
        assertEquals(1, perfil.getTotalDonacionesHistoricas());
    }

    @Test void persisteDesbloqueosRechazaCompletarLaBloqueadaYNotificaSoloLosLogrosNuevos() {
        var perfil = donante(); perfil.setMedioPreferido(new ar.edu.utn.frba.domain.medioContacto.MedioContacto(TipoMedio.EMAIL, "secuencia@example.invalid"));
        var primera = servicio.crearMision(new MisionCreateRequest("DONACIONES_EXITOSAS", "Primera", "Primera", "COLABORADOR", 1, 1, true,
                new InsigniaCreateRequest("Primera", "", null)));
        var segunda = servicio.crearMision(new MisionCreateRequest("DONACIONES_EXITOSAS", "Segunda", "Segunda", "COLABORADOR", 2, 2, true,
                new InsigniaCreateRequest("Segunda", "", null)));
        var futura = servicio.crearMision(new MisionCreateRequest("DONACIONES_EXITOSAS", "Futura", "Futura", "SOSTENEDOR", 1, 1, true,
                new InsigniaCreateRequest("Futura", "", null)));
        em.flush(); em.clear();
        var publisher = org.mockito.Mockito.mock(ar.edu.utn.frba.event.IncentivoPublisher.class);
        var publicaciones = org.mockito.Mockito.mock(ar.edu.utn.frba.service.publicacion.PublicacionAutomaticaService.class);
        var donanteService = new ar.edu.utn.frba.service.Donante.imp.DonanteServiceImpl(donantes, misiones, publisher, metricas, publicaciones);
        var consulta = new ar.edu.utn.frba.service.mision.imp.MisionServiceImp(donantes, donanteService, publisher);
        var estados = consulta.findMisionesByDonanteId(perfil.getDonanteId());
        assertEquals("EN_PROGRESO", estados.getFirst().estado()); assertEquals("BLOQUEADA", estados.get(1).estado());
        assertThrows(ar.edu.utn.frba.exceptions.BusinessException.class,
                () -> consulta.completarMisionDeUnDonante(perfil.getDonanteId(), segunda.id()));
        org.mockito.Mockito.verifyNoInteractions(publisher);
        for (int i = 0; i < 3; i++) {
            var donacion = new DonacionProcesada(); donacion.setDonanteId(perfil.getDonanteId()); donacion.setDonacionId((long)i);
            donacion.setEstado(EstadoDonacion.RECIBIDA_EXITOSAMENTE); donacion.setValorEstimado(BigDecimal.ONE);
            donacion.setCantidadBienes(1); donacion.setFechaDonacion(LocalDateTime.now());
            donanteService.procesarDonacion(donacion); em.flush(); em.clear();
            if (i == 0) {
                var inicial = consulta.findMisionesByDonanteId(perfil.getDonanteId());
                assertEquals("COMPLETADA", inicial.getFirst().estado());
                assertEquals("EN_PROGRESO", inicial.get(1).estado()); assertEquals(0, inicial.get(1).progresoActual());
                assertEquals("BLOQUEADA", inicial.get(2).estado());
            }
        }
        var persistido = donantes.findByDonanteId(perfil.getDonanteId()).orElseThrow();
        assertEquals(CategoriaDonante.SOSTENEDOR, persistido.getCategoriaActual());
        assertEquals(2, persistido.getInsigniasObtenidas().size()); assertEquals(2, persistido.getTotalMisionesCumplidas());
        var finalizadas = consulta.findMisionesByDonanteId(perfil.getDonanteId());
        assertEquals(futura.id(), finalizadas.get(2).id()); assertEquals("EN_PROGRESO", finalizadas.get(2).estado());
        assertEquals(0, finalizadas.get(2).progresoActual());
        org.mockito.Mockito.verify(publisher, org.mockito.Mockito.times(2)).publicarMisionCumplida(org.mockito.ArgumentMatchers.any());
        org.mockito.Mockito.verify(publisher).publicarCambioCategoria(org.mockito.ArgumentMatchers.any());
    }
}
