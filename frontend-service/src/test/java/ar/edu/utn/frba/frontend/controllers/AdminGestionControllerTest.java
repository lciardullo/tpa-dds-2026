package ar.edu.utn.frba.frontend.controllers;

import ar.edu.utn.frba.frontend.dto.*;
import ar.edu.utn.frba.frontend.services.*;
import ar.edu.utn.frba.frontend.services.imagenes.ImagenesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AdminGestionControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean LogisticaApiService logistica;
    @MockitoBean DonantesApiService donantes;
    @MockitoBean UsuarioSesionService usuarios;
    @MockitoBean ImagenesService imagenes;

    @BeforeEach void datos() {
        when(usuarios.actual()).thenReturn(new UsuarioActualDTO("Admin", "AD", "ADMIN", "Administrador", "/admin", Map.of(), null, 0, "1"));
        when(logistica.obtenerChoferes()).thenReturn(List.of(new ChoferDTO(2L, "Ana", "Pérez", "12345678", "11223344", true)));
        when(donantes.obtenerCategorias()).thenReturn(List.of(new CategoriaDTO(3L, "Alimentos", false, true,
                List.of(new CategoriaDTO.SubCategoriaResumenDTO(4L, "Leche")))));
        when(donantes.obtenerRubros()).thenReturn(List.of(new RubroDTO(5L, "Textil")));
    }

    MockHttpSession sesion(String rol) {
        var s = new MockHttpSession();
        s.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(UsernamePasswordAuthenticationToken.authenticated("qa", null,
                        AuthorityUtils.createAuthorityList("ROLE_" + rol))));
        return s;
    }
    String pantalla(String ruta, MockHttpSession s) throws Exception {
        return mvc.perform(get(ruta).session(s)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }
    String csrf(String html) {
        var m = Pattern.compile("name=\"_csrf\"\\s+value=\"([^\"]+)\"").matcher(html);
        assertTrue(m.find()); return m.group(1);
    }

    @Test void altaYEdicionDeChoferDesdeLaVista() throws Exception {
        var pagina = ar.edu.utn.frba.frontend.dto.Pagina.deLista(logistica.obtenerChoferes(), 0);
        when(logistica.choferes("", 0)).thenReturn(pagina);
        var s = sesion("ADMIN"); var html = pantalla("/admin/choferes", s);
        assertTrue(html.contains("12345678")); assertTrue(html.contains("/admin/choferes/2/baja"));
        mvc.perform(post("/admin/choferes").session(s).param("_csrf", csrf(html)).param("nombre", " Ana ")
                .param("apellido", " Pérez ").param("dni", "12345678").param("telefono", "11223344"))
                .andExpect(redirectedUrl("/admin/choferes")).andExpect(flash().attributeExists("mensaje"));
        verify(logistica).crearChofer(new ChoferForm("Ana", "Pérez", "12345678", "11223344"));
        mvc.perform(post("/admin/choferes/2").session(s).param("_csrf", csrf(html)).param("nombre", "Ana")
                .param("apellido", "Pérez").param("dni", "12345678").param("telefono", "11999999"))
                .andExpect(flash().attributeExists("mensaje"));
        verify(logistica).actualizarChofer(2L, new ChoferForm("Ana", "Pérez", "12345678", "11999999"));
    }

    @Test void creaCategoriasSubcategoriasYRubrosConSusDatos() throws Exception {
        var s = sesion("ADMIN"); var html = pantalla("/admin/catalogos", s);
        assertTrue(html.contains("Alimentos")); assertTrue(html.contains("Leche")); assertTrue(html.contains("Textil"));
        var token = csrf(html);
        mvc.perform(post("/admin/catalogos/categorias").session(s).param("_csrf", token).param("nombre", " Ropa ")
                .param("requiereEstado", "true")).andExpect(flash().attributeExists("mensaje"));
        verify(donantes).crearCategoria("Ropa", true, false);
        mvc.perform(post("/admin/catalogos/categorias/3/subcategorias").session(s).param("_csrf", token).param("nombre", "Fideos"))
                .andExpect(flash().attributeExists("mensaje"));
        verify(donantes).crearSubCategoria(3L, "Fideos");
        mvc.perform(post("/admin/catalogos/rubros").session(s).param("_csrf", token).param("nombre", " Comercio "))
                .andExpect(flash().attributeExists("mensaje"));
        verify(donantes).crearRubro("Comercio");
        mvc.perform(post("/admin/catalogos/rubros").session(s).param("_csrf", token).param("nombre", " "))
                .andExpect(flash().attributeExists("error"));
        verify(donantes, times(1)).crearRubro(any());
    }

    private RutaDTO ruta(String estadoRuta, String estadoEntrega) {
        return new RutaDTO(7L, "Prueba", null, new ChoferDTO(2L, "Ana", "Pérez", "12345678", "11223344", true),
                List.of(new EntregaDTO(10L, estadoEntrega, null, null, null, 20L)), estadoRuta, LocalDateTime.now(), null);
    }

    @Test void adminResuelveRevisionDeUnaRutaFinalizadaConLasTresOpciones() throws Exception {
        var ruta = ruta("FINALIZADA", "EN_REVISION");
        when(logistica.obtenerRutas()).thenReturn(List.of(ruta)); when(logistica.obtenerRuta(7L)).thenReturn(ruta);
        var s = sesion("ADMIN"); var html = pantalla("/admin/rutas", s);
        assertTrue(html.contains("Resolver revisión"));
        for (String accion : List.of("RESOLVER_EN_DEPOSITO", "RESOLVER_ASIGNADA", "RESOLVER_ENTREGADA")) {
            assertTrue(html.contains("value=\"" + accion + "\""));
            mvc.perform(post("/admin/rutas/7/entregas/10").session(s).param("_csrf", csrf(html))
                    .param("accion", accion).param("motivo", " Verificado ").param("regresoDeposito", "true"))
                    .andExpect(flash().attributeExists("mensaje"));
            verify(logistica).actualizarEntrega(7L, 10L, new ActualizarEntregaDTO(accion, null, "Verificado", null));
        }
        mvc.perform(post("/admin/rutas/7/entregas/10").session(s).param("_csrf", csrf(html))
                .param("accion", "RESOLVER_ASIGNADA")).andExpect(flash().attributeExists("error"));
    }

    @Test void desplegableOfreceSoloAccionesCompatiblesYEnviaElMotivo() throws Exception {
        var ruta = ruta("EN_CURSO", "EN_RUTA");
        when(logistica.obtenerRutas()).thenReturn(List.of(ruta)); when(logistica.obtenerRuta(7L)).thenReturn(ruta);
        var s = sesion("ADMIN"); var html = pantalla("/admin/rutas", s);
        assertTrue(html.contains("<details>")); assertTrue(html.contains("value=\"CONFIRMAR\""));
        assertFalse(html.contains("value=\"VOLVER_A_PENDIENTE\""));
        mvc.perform(post("/admin/rutas/7/entregas/10").session(s).param("_csrf", csrf(html))
                .param("accion", "FALLAR").param("motivo", " Entidad cerrada ").param("replanificable", "true"))
                .andExpect(flash().attributeExists("mensaje"));
        verify(logistica).actualizarEntrega(7L, 10L, new ActualizarEntregaDTO("FALLAR", null, "Entidad cerrada", true));
        mvc.perform(post("/admin/rutas/7/entregas/10").session(s).param("_csrf", csrf(html))
                .param("accion", "FALLAR").param("replanificable", "true"))
                .andExpect(flash().attributeExists("error"));
        verify(logistica, times(1)).actualizarEntrega(any(), any(), any());
    }

    @Test void permiteRevisarNoRecibidasDeRutasFinalizadasPeroExigeRegresoAlDeposito() throws Exception {
        var ruta = ruta("FINALIZADA", "NO_RECIBIDA");
        when(logistica.obtenerRutas()).thenReturn(List.of(ruta)); when(logistica.obtenerRuta(7L)).thenReturn(ruta);
        var s = sesion("ADMIN"); var html = pantalla("/admin/rutas", s);
        assertTrue(html.contains("value=\"VOLVER_A_PENDIENTE\"")); assertFalse(html.contains("value=\"CONFIRMAR\""));
        mvc.perform(post("/admin/rutas/7/entregas/10").session(s).param("_csrf", csrf(html)).param("accion", "VOLVER_A_PENDIENTE"))
                .andExpect(flash().attributeExists("error"));
        verify(logistica, never()).actualizarEntrega(any(), any(), any());
        mvc.perform(post("/admin/rutas/7/entregas/10").session(s).param("_csrf", csrf(html))
                .param("accion", "VOLVER_A_PENDIENTE").param("regresoDeposito", "true"))
                .andExpect(flash().attributeExists("mensaje"));
        verify(logistica).actualizarEntrega(7L, 10L, new ActualizarEntregaDTO("VOLVER_A_PENDIENTE", null, null, null));
    }

    @Test void asignaChoferSoloPorPostConCsrfYBloqueaOtrosRoles() throws Exception {
        when(logistica.obtenerRutas()).thenReturn(List.of(ruta("PENDIENTE", "PENDIENTE")));
        var s = sesion("ADMIN"); var html = pantalla("/admin/rutas", s);
        assertTrue(html.contains("/admin/rutas/7/chofer"));
        mvc.perform(post("/admin/rutas/7/chofer").session(s).param("_csrf", csrf(html)).param("choferId", "2"))
                .andExpect(flash().attributeExists("mensaje"));
        verify(logistica).asignarChofer(7L, 2L);
        mvc.perform(post("/admin/choferes/2/baja").session(s)).andExpect(redirectedUrl("/403?csrf"));
        verify(logistica, never()).darDeBajaChofer(any());
        mvc.perform(get("/admin/choferes").session(sesion("DONANTE"))).andExpect(status().isNotFound());
        mvc.perform(get("/admin/catalogos").session(sesion("ENTIDAD"))).andExpect(status().isNotFound());
    }
}
