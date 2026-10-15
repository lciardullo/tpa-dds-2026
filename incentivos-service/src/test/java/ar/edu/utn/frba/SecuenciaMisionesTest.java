package ar.edu.utn.frba;

import ar.edu.utn.frba.domain.*;
import ar.edu.utn.frba.domain.enumeracion.*;
import ar.edu.utn.frba.domain.insignia.Insignia;
import ar.edu.utn.frba.domain.mision.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class SecuenciaMisionesTest {
    Donante perfil() {
        var d = new Donante(); d.setCategoriaActual(CategoriaDonante.COLABORADOR); return d;
    }
    ProgresoMision agregar(Donante d, long id, CategoriaDonante categoria, int orden, int objetivo) {
        var m = new MisionDonacionesExitosas(); m.setId(id); m.setCategoria(categoria); m.setOrden(orden);
        m.setActiva(true); m.setObjetivo(objetivo); m.setInsignia(new Insignia());
        var p = new ProgresoMision(); p.setMision(m); p.setObjetivo(objetivo); p.setEstado(EstadoProgresoMision.EN_PROGRESO);
        d.agregarProgresoMision(p); return p;
    }
    void donar(Donante d) {
        var donacion = new DonacionProcesada(); donacion.setValorEstimado(BigDecimal.ONE);
        donacion.setEstado(EstadoDonacion.RECIBIDA_EXITOSAMENTE); donacion.setFechaDonacion(LocalDateTime.now());
        d.actualizarAnalitica(donacion); d.recalcularCategoria();
    }
    @Test void soloAvanzaLaPrimeraPorOrdenSinCompartirLaDonacionQueLaCompleta() {
        var d = perfil();
        var segunda = agregar(d, 2, CategoriaDonante.COLABORADOR, 2, 2);
        var primera = agregar(d, 1, CategoriaDonante.COLABORADOR, 1, 2);
        var futura = agregar(d, 3, CategoriaDonante.SOSTENEDOR, 1, 1);
        d.recalcularCategoria();
        assertSame(primera, d.obtenerMisionActual()); assertEquals(EstadoProgresoMision.BLOQUEADA, segunda.getEstado());
        donar(d); assertEquals(1, primera.getValorActual()); assertEquals(0, segunda.getValorActual());
        donar(d); assertEquals(EstadoProgresoMision.COMPLETADA, primera.getEstado());
        assertSame(segunda, d.obtenerMisionActual()); assertEquals(0, segunda.getValorActual());
        assertEquals(EstadoProgresoMision.EN_PROGRESO, segunda.getEstado()); assertEquals(EstadoProgresoMision.BLOQUEADA, futura.getEstado());
        assertEquals(1, d.getInsigniasObtenidas().size());
    }
    @Test void asciendeSoloAlCompletarLaSerieYAbreLaPrimeraDeLaNuevaCategoria() {
        var d = perfil(); var primera = agregar(d, 1, CategoriaDonante.COLABORADOR, 1, 1);
        agregar(d, 2, CategoriaDonante.COLABORADOR, 2, 1);
        var siguiente = agregar(d, 3, CategoriaDonante.SOSTENEDOR, 1, 1);
        var ultima = agregar(d, 4, CategoriaDonante.TRANSFORMADOR, 1, 1);
        donar(d); assertEquals(CategoriaDonante.COLABORADOR, d.getCategoriaActual());
        donar(d); assertEquals(CategoriaDonante.SOSTENEDOR, d.getCategoriaActual()); assertSame(siguiente, d.obtenerMisionActual());
        assertEquals(0, siguiente.getValorActual());
        donar(d); assertEquals(CategoriaDonante.TRANSFORMADOR, d.getCategoriaActual()); assertSame(ultima, d.obtenerMisionActual());
        donar(d); assertNull(d.obtenerMisionActual()); assertEquals(4, d.getTotalMisionesCumplidas());
        assertEquals(1, primera.getValorActual()); assertEquals(4, d.getInsigniasObtenidas().size());
    }
    @Test void noAsciendeSiLaCategoriaNoTieneMisionesNiSeDesbloqueaUnaCategoriaFutura() {
        var d = perfil(); var futura = agregar(d, 1, CategoriaDonante.SOSTENEDOR, 1, 1);
        donar(d); assertEquals(CategoriaDonante.COLABORADOR, d.getCategoriaActual());
        assertEquals(EstadoProgresoMision.BLOQUEADA, futura.getEstado()); assertEquals(0, futura.getValorActual());
    }
    @Test void conservaLogrosYProgresoPrevioAlNormalizarMisionesQueAntesAvanzabanEnParalelo() {
        var d = perfil(); var primera = agregar(d, 1, CategoriaDonante.COLABORADOR, 1, 3);
        var segunda = agregar(d, 2, CategoriaDonante.COLABORADOR, 2, 3); segunda.setValorActual(1);
        d.recalcularCategoria(); donar(d);
        assertEquals(1, primera.getValorActual()); assertEquals(1, segunda.getValorActual());
        assertEquals(EstadoProgresoMision.BLOQUEADA, segunda.getEstado());
        primera.completar(); var fecha = primera.getCompletadaEn(); d.verificarMisionesCompletadas(); d.recalcularCategoria();
        donar(d); assertEquals(fecha, primera.getCompletadaEn()); assertEquals(1, d.getInsigniasObtenidas().size());
    }
    @Test void eliminarLaActualPermiteContinuarSinBorrarSusLogrosAnteriores() {
        var d = perfil(); var primera = agregar(d, 1, CategoriaDonante.COLABORADOR, 1, 2);
        var segunda = agregar(d, 2, CategoriaDonante.COLABORADOR, 2, 2);
        primera.getMision().setEliminada(true); primera.getMision().setActiva(false);
        d.recalcularCategoria(); assertSame(segunda, d.obtenerMisionActual());
    }
    @Test void rachaCuentaMesesDistintosEIgnoraEventosViejosYReiniciaTrasUnMesSinDonar() {
        var m = new MisionRacha(); m.setObjetivo(3); var p = new ProgresoMision();
        for (var fecha : new LocalDateTime[]{LocalDateTime.of(2026,1,1,0,0),LocalDateTime.of(2026,1,20,0,0),LocalDateTime.of(2026,2,1,0,0)}) {
            var donacion = new DonacionProcesada(); donacion.setFechaDonacion(fecha); m.actualizarProgreso(p, donacion);
        }
        assertEquals(2, p.getValorActual());
        var vieja = new DonacionProcesada(); vieja.setFechaDonacion(LocalDateTime.of(2025,12,1,0,0)); m.actualizarProgreso(p, vieja);
        assertEquals(2, p.getValorActual());
        var tardia = new DonacionProcesada(); tardia.setFechaDonacion(LocalDateTime.of(2026,4,1,0,0)); m.actualizarProgreso(p, tardia);
        assertEquals(1, p.getValorActual());
    }
}
