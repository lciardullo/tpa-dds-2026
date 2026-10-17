package ar.edu.utn.frba.frontend.services;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.admin.AdminEntregasService;
import ar.edu.utn.frba.frontend.services.imagenes.ImagenesService;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminEntregasServiceTest {
    private final LogisticaApiService logistica = mock(LogisticaApiService.class);
    private final ImagenesService imagenes = mock(ImagenesService.class);
    private final AdminEntregasService service = new AdminEntregasService(logistica);

    @Test void adminNoPuedeCargarFotosDeRecepcion() {
        var archivo = new org.springframework.mock.web.MockMultipartFile("fotos", "recepcion.jpg", "image/jpeg", new byte[]{1});
        assertThrows(org.springframework.security.access.AccessDeniedException.class, () ->
                service.registrar(1L, 10L, "CONFIRMAR", null, null, false, List.of(archivo), false));
        verifyNoInteractions(logistica, imagenes);
    }

    @Test void noEnviaNiCargaFotosSiLaEntregaNoPerteneceALaRutaOYaFueEntregada() {
        var entrega = new EntregaDTO(10L, "ENTREGADA", null, null, null, 20L);
        when(logistica.obtenerRuta(1L)).thenReturn(new RutaDTO(1L, "Ruta", null, null, List.of(entrega), "EN_CURSO", null, null));
        assertThrows(IllegalArgumentException.class, () -> service.registrar(1L, 99L, "CONFIRMAR", null, null, false, null, false));
        assertThrows(IllegalArgumentException.class, () -> service.registrar(1L, 10L, "FALLAR", "Cerrado", true, false, null, false));
        verifyNoInteractions(imagenes);
        verify(logistica, never()).actualizarEntrega(any(), any(), any());
    }
}
