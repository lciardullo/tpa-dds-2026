package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.bien.BienDonado;
import ar.edu.utn.frba.domain.categoria.SubCategoria;
import ar.edu.utn.frba.domain.donacion.Donacion;
import ar.edu.utn.frba.domain.donacion.DonacionSegmentada;
import ar.edu.utn.frba.domain.enumeracion.Estado;
import ar.edu.utn.frba.domain.enumeracion.UnidadMedida; // Asegurate de tener este enum creado
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class DonacionTest {

    @Test
    public void laDonacionSeSegmentaCorrectamenteSegunReglasDeNegocio() {
        // 1. ARRANGE (Preparar los datos de prueba)

        // Creamos las subcategorías
        SubCategoria catFideos = new SubCategoria("Fideos Secos", false, true); // Perecedero = true
        SubCategoria catSillas = new SubCategoria("Sillas", true, false);       // Requiere Estado = true

        // Creamos los bienes (simulando lo que ingresa el usuario)
        // Dos fideos con la MISMA fecha de vencimiento
        BienDonado fideos1 = new BienDonado("Fideos Maroli", new BigDecimal("5"), null,
                LocalDate.of(2026, 12, 1), null, UnidadMedida.KG, catFideos);
        BienDonado fideos2 = new BienDonado("Fideos Lucchetti", new BigDecimal("3"), null,
                LocalDate.of(2026, 12, 1), null, UnidadMedida.KG, catFideos);

        // Un fideo con DISTINTA fecha de vencimiento
        BienDonado fideos3 = new BienDonado("Fideos Matarazzo", new BigDecimal("2"), null,
                LocalDate.of(2027, 5, 10), null, UnidadMedida.KG, catFideos);

        // Dos sillas con DISTINTO estado
        BienDonado sillaUsada = new BienDonado("Silla de madera", new BigDecimal("4"), null,
                null, Estado.USADO, UnidadMedida.KG, catSillas);
        BienDonado sillaNueva = new BienDonado("Silla de plástico", new BigDecimal("1"), null,
                null, Estado.NUEVO, UnidadMedida.KG, catSillas);

        // Metemos todo en una sola Carga/Donación inicial
        Donacion cargaIngresada = new Donacion("Caja de donación múltiple");
        cargaIngresada.agregarBien(fideos1);
        cargaIngresada.agregarBien(fideos2);
        cargaIngresada.agregarBien(fideos3);
        cargaIngresada.agregarBien(sillaUsada);
        cargaIngresada.agregarBien(sillaNueva);

        // 2. ACT (Ejecutar la lógica de negocio)
        List<DonacionSegmentada> resultado = cargaIngresada.segmentarDonaciones();

        // 3. ASSERT (Verificar que el resultado sea el correcto)

        // De 5 bienes ingresados, esperamos 4 donaciones resultantes (porque fideos1 y fideos2 se suman)
        Assertions.assertEquals(4, resultado.size(), "Deberían generarse exactamente 4 donaciones segmentadas.");

        // Verificamos que los fideos de diciembre se sumaron correctamente (5 + 3 = 8)
        DonacionSegmentada grupoFideosDiciembre = resultado.stream()
                .filter(d -> catFideos.equals(d.getSubCategoria()) && d.getFechaVencimiento() != null && d.getFechaVencimiento().equals(LocalDate.of(2026, 12, 1)))
                .findFirst()
                .orElseThrow();

        Assertions.assertEquals(new BigDecimal("8"), grupoFideosDiciembre.getCantidad(), "La cantidad de los bienes idénticos agrupados debe ser 8.");
    }
}