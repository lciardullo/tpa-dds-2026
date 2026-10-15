package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.AdminDonacionesVistas.DonacionNuevaForm;
import ar.edu.utn.frba.frontend.dto.CategoriaDTO;
import ar.edu.utn.frba.frontend.services.admin.AdminDonacionesService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminDonacionesServiceTest {
    private final DonantesApiService api = mock(DonantesApiService.class);
    private final AdminDonacionesService service = new AdminDonacionesService(api);

    @Test void listadoAdminUsaIdDelSegmentoYCantidadAgrupada() {
        var bien = new ar.edu.utn.frba.frontend.dto.DonacionDTO.BienDonadoDTO("Camperas",
                new BigDecimal("5"), null, "USADO", "UNIDAD", null);
        when(api.obtenerDonacionesSegmentadas()).thenReturn(List.of(
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(71L, 10L, UUID.randomUUID(), bien, "En Depósito", null),
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(72L, 10L, UUID.randomUUID(), bien, "En Traslado", 9L)));
        var filas = service.filasAdmin();
        assertEquals(71L, filas.getFirst().idSegmentada());
        assertEquals("5 u.", filas.getFirst().cantidad());
        assertTrue(filas.getFirst().asignable());
        assertEquals("En traslado", filas.getLast().estado());
        assertFalse(filas.getLast().asignable());
        assertEquals("Entidad #9", filas.getLast().entidad());
        verify(api, never()).obtenerDonaciones();
    }

    @Test void vencidaNoOfreceAsignacion() {
        var bien = new ar.edu.utn.frba.frontend.dto.DonacionDTO.BienDonadoDTO("Conservas", BigDecimal.ONE,
                java.time.LocalDate.now().minusDays(1), null, "UNIDAD", null);
        when(api.obtenerDonacionesSegmentadas()).thenReturn(List.of(
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(71L, 10L, UUID.randomUUID(), bien, "En Depósito", null)));
        assertFalse(service.filasAdmin().getFirst().asignable());
        assertEquals("En depósito", service.filasAdmin().getFirst().estado());
        assertTrue(service.filasAdmin().getFirst().puedeMarcarVencida());
    }

    @Test void vencimientoPersistidoSeMuestraSinOfrecerMarcarNiAsignar() {
        var bien = new ar.edu.utn.frba.frontend.dto.DonacionDTO.BienDonadoDTO("Conservas", BigDecimal.ONE,
                java.time.LocalDate.now().minusDays(1), null, "UNIDAD", null);
        when(api.obtenerDonacionesSegmentadas()).thenReturn(List.of(
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(71L, 10L, UUID.randomUUID(), bien, "Vencida", null)));
        var fila = service.filasAdmin().getFirst();
        assertEquals("Vencida", fila.estado()); assertFalse(fila.asignable()); assertFalse(fila.puedeMarcarVencida());
    }

    @Test void listadoDelDonanteMuestraEstadosRealesDeSusSegmentos() {
        UUID propio = UUID.randomUUID();
        UUID ajeno = UUID.randomUUID();
        var bien = new ar.edu.utn.frba.frontend.dto.DonacionDTO.BienDonadoDTO("Conservas", BigDecimal.ONE,
                java.time.LocalDate.now().minusDays(1), null, "UNIDAD", null);
        when(api.obtenerDonacionesSegmentadas()).thenReturn(List.of(
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(71L, 10L, propio, bien, "En Traslado", 9L),
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(72L, 10L, propio, bien, "Entregada", 9L),
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(73L, 11L, ajeno, bien, "Entregada", 8L),
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(74L, 12L, propio, bien, "Entrega Fallida", 9L),
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(75L, 12L, propio, bien, "Lista Para Entregar", 9L)));

        var filas = service.filas(propio);

        assertEquals(List.of("En traslado", "Entregada", "Entrega fallida", "Lista para entregar"),
                filas.stream().map(f -> f.estado()).toList());
        assertEquals(List.of(71L, 72L, 74L, 75L), filas.stream().map(f -> f.idSegmentada()).toList());
        assertTrue(filas.stream().allMatch(f -> "Entidad #9".equals(f.entidad())));
        verify(api, never()).obtenerDonaciones();
        verify(api, never()).obtenerDonacionesAsignadas();
    }

    @Test void donanteSinSegmentosNoVeDonacionesAjenas() {
        var bien = new ar.edu.utn.frba.frontend.dto.DonacionDTO.BienDonadoDTO("Abrigos", BigDecimal.ONE, null, null, "UNIDAD", null);
        when(api.obtenerDonacionesSegmentadas()).thenReturn(List.of(
                new ar.edu.utn.frba.frontend.dto.DonacionSegmentadaDTO(71L, 10L, UUID.randomUUID(), bien, "En Traslado", 9L)));
        assertTrue(service.filas(UUID.randomUUID()).isEmpty());
    }

    private void categoria(boolean estado, boolean vencimiento) {
        when(api.obtenerCategorias()).thenReturn(List.of(new CategoriaDTO(1L, "Alimentos", estado,
                vencimiento, List.of(new CategoriaDTO.SubCategoriaResumenDTO(2L, "Conservas")))));
    }

    private DonacionNuevaForm form(String estado, String vencimiento) {
        return new DonacionNuevaForm(UUID.randomUUID(), "Donación", List.of("Conservas"), List.of(2L),
                List.of(BigDecimal.ONE), List.of("UNIDAD"), List.of(estado), List.of(vencimiento),
                List.of(BigDecimal.ONE), List.of(BigDecimal.ONE));
    }

    @Test void fechaObligatoriaFaltanteNoEnviaLaDonacion() {
        categoria(false, true);
        var error = assertThrows(IllegalArgumentException.class, () -> service.registrar(form("", "")));
        assertTrue(error.getMessage().contains("requiere fecha de vencimiento"));
        verify(api, never()).crearDonacion(any());
    }

    @Test void estadoObligatorioFaltanteNoEnviaLaDonacion() {
        categoria(true, false);
        var error = assertThrows(IllegalArgumentException.class, () -> service.registrar(form("", "")));
        assertTrue(error.getMessage().contains("requiere indicar su estado"));
        verify(api, never()).crearDonacion(any());
    }

    @Test void permiteFechaVaciaCuandoLaCategoriaNoLaRequiere() {
        categoria(false, false);
        service.registrar(form("", ""));
        verify(api).crearDonacion(argThat(d -> d.bienesDonados().getFirst().fechaVencimiento() == null));
    }

    @Test void conservaLaFechaValidaDeUnaCategoriaPerecedera() {
        categoria(false, true);
        service.registrar(form("", "2027-01-01"));
        verify(api).crearDonacion(argThat(d -> d.bienesDonados().getFirst().fechaVencimiento()
                .equals(java.time.LocalDate.of(2027, 1, 1))));
    }
}
