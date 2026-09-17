package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.Categoria;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.donacion.Segmentador;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class CategoriaYSegmentacionTest {
    @Test
    void subCategoriaHeredaLasReglasDeSuCategoria() {
        Categoria alimentos = new Categoria("Alimentos", false, true);
        SubCategoria arroz = alimentos.agregarSubCategoria("Arroz");
        assertFalse(arroz.requiereEstado());
        assertTrue(arroz.requiereFechaVencimiento());
        assertSame(alimentos, arroz.getCategoria());
    }

    @Test
    void exigeLosDatosConfiguradosPorLaCategoria() {
        SubCategoria arroz = new Categoria("Alimentos", false, true)
                .agregarSubCategoria("Arroz");
        assertThrows(IllegalArgumentException.class, () ->
                new BienDonado("Bolsa", 2.0, null, null, null, UnidadMedida.KG, arroz));

        SubCategoria silla = new Categoria("Mobiliario", true, false)
                .agregarSubCategoria("Sillas");
        assertThrows(IllegalArgumentException.class, () ->
                new BienDonado("Silla", 1.0, null, null, null, UnidadMedida.UNIDAD, silla));
    }

    @Test
    void agrupaBienesCompatiblesSumandoSusCantidades() {
        SubCategoria arroz = new Categoria("Alimentos", false, true)
                .agregarSubCategoria("Arroz");
        LocalDate vencimiento = LocalDate.of(2027, 1, 1);
        Donacion donacion = new Donacion(UUID.randomUUID(), "Alimentos secos");
        donacion.agregarBien(bien("Bolsa grande", 10, vencimiento, null, arroz, UnidadMedida.KG));
        donacion.agregarBien(bien("Bolsa chica", 5, vencimiento, null, arroz, UnidadMedida.KG));

        List<DonacionSegmentada> resultado = Segmentador.segmentarDonacion(donacion);
        assertEquals(1, resultado.size());
        DonacionSegmentada segmentada = resultado.getFirst();
        assertEquals(0, segmentada.getCantidadTotal().compareTo(java.math.BigDecimal.valueOf(15)));
        assertEquals(2, segmentada.getBienesDonados().size());
        assertTrue(segmentada.getBienesDonados().stream()
                .allMatch(bien -> bien.getDonacionSegmentada() == segmentada));
    }

    @Test
    void separaPerecederosPorVencimientoYArticulosPorEstado() {
        SubCategoria tomate = new Categoria("Alimentos", false, true)
                .agregarSubCategoria("Tomate");
        Donacion alimentos = new Donacion(UUID.randomUUID(), "Tomates");
        alimentos.agregarBien(bien("Caja", 2, LocalDate.of(2027, 1, 1), null, tomate, UnidadMedida.UNIDAD));
        alimentos.agregarBien(bien("Caja", 2, LocalDate.of(2027, 2, 1), null, tomate, UnidadMedida.UNIDAD));
        assertEquals(2, Segmentador.segmentarDonacion(alimentos).size());

        SubCategoria silla = new Categoria("Mobiliario", true, false)
                .agregarSubCategoria("Sillas");
        Donacion muebles = new Donacion(UUID.randomUUID(), "Sillas");
        muebles.agregarBien(bien("Silla", 2, null, Estado.NUEVO, silla, UnidadMedida.UNIDAD));
        muebles.agregarBien(bien("Silla", 3, null, Estado.USADO, silla, UnidadMedida.UNIDAD));
        assertEquals(2, Segmentador.segmentarDonacion(muebles).size());
    }

    private BienDonado bien(String descripcion, double cantidad, LocalDate vencimiento,
                            Estado estado, SubCategoria subCategoria, UnidadMedida unidad) {
        return new BienDonado(descripcion, cantidad, null, vencimiento, estado, unidad, subCategoria);
    }
}
