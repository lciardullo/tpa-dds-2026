package ar.edu.utn.frba.frontend.services.imagenes;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.*;
import ar.edu.utn.frba.frontend.security.SesionUsuario;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FotosEntidadTest {
    private final LogisticaApiService logistica = mock(LogisticaApiService.class);
    private final UsuarioSesionService usuarios = mock(UsuarioSesionService.class);
    private final ImagenesService imagenes = mock(ImagenesService.class);
    private final SesionUsuario sesion = mock(SesionUsuario.class);
    private final FotosEntregasService service = new FotosEntregasService(logistica, usuarios, imagenes, sesion);

    private void perfil(String rol, String id) {
        when(sesion.autenticada()).thenReturn(true);
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Usuario", "U", rol, "Rol", "/", Map.of(), null, 0, id));
    }
    private EntregaDTO entrega(long entidad, String estado) {
        return new EntregaDTO(10L, estado, null, new EntregaDTO.EntidadEntregaDTO(entidad, "Entidad", null), null, 20L);
    }

    @Test void soloEntidadPropietariaPuedeAdjuntarFotosDeUnaEntregaConfirmada() {
        perfil("BENEFICIARIA", "7");
        when(logistica.obtenerEntregas()).thenReturn(List.of(entrega(7, "ENTREGADA")));
        var fotos = List.of("/imagenes/9d637d09-adc7-4040-aef9-fb83229a7766.jpg");
        when(imagenes.guardarComprobantes(null, false, java.util.Set.of("BENEFICIARIA:7"))).thenReturn(fotos);
        service.actualizarEntidad(10L, null, false);
        verify(logistica).actualizarFotosEntrega(10L, fotos, false);
    }
    @Test void entidadNoPuedeAdjuntarFotosAEntregaAjenaNiSinConfirmar() {
        perfil("BENEFICIARIA", "7");
        when(logistica.obtenerEntregas()).thenReturn(List.of(entrega(8, "ENTREGADA")));
        assertThrows(IllegalArgumentException.class, () -> service.actualizarEntidad(10L, null, false));
        when(logistica.obtenerEntregas()).thenReturn(List.of(entrega(7, "EN_RUTA")));
        assertThrows(IllegalArgumentException.class, () -> service.actualizarEntidad(10L, null, false));
        verifyNoInteractions(imagenes);
        verify(logistica, never()).actualizarFotosEntrega(any(), any(), anyBoolean());
    }
    @Test void adminYDonanteNoPuedenUsarLaCargaDeRecepcion() {
        for (String rol : List.of("ADMIN", "DONANTE")) {
            perfil(rol, "7");
            assertThrows(AccessDeniedException.class, () -> service.actualizarEntidad(10L, null, false));
        }
        verifyNoInteractions(logistica, imagenes);
    }
}
