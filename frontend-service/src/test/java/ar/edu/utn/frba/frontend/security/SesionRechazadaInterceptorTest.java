package ar.edu.utn.frba.frontend.security;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SesionRechazadaInterceptorTest {

    private final SesionRechazadaInterceptor interceptor = new SesionRechazadaInterceptor(new PanelPorRol(new RolesProperties("ENTIDAD")));
    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final MockHttpSession session = new MockHttpSession();

    @AfterEach
    void limpiar() {
        SecurityContextHolder.clearContext();
    }

    private ModelAndView vistaOriginal() {
        request.setSession(session);
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                "ana", null, List.of(new SimpleGrantedAuthority("ROLE_DONANTE"))));
        ModelAndView mv = new ModelAndView("donante/dashboard");
        mv.addObject("datos", "no deben ir como query params");
        return mv;
    }

    @Test
    void sinMarcaNoCambiaNada() {
        ModelAndView mv = vistaOriginal();

        interceptor.postHandle(request, response, new Object(), mv);

        assertEquals("donante/dashboard", mv.getViewName());
        assertEquals(200, response.getStatus());
    }

    @Test
    void con401CierraLaSesionYRedirigeAlLoginSinArrastrarElModel() {
        ModelAndView mv = vistaOriginal();
        request.setAttribute(TokenRelayFilter.ATTR_RECHAZO, 401);

        interceptor.postHandle(request, response, new Object(), mv);

        assertEquals("redirect:/login?expirada", mv.getViewName());
        assertTrue(mv.getModel().isEmpty());
        assertTrue(session.isInvalid());
    }

    @Test
    void con403MuestraLaPaginaDeAccesoDenegadoSinCerrarLaSesion() {
        ModelAndView mv = vistaOriginal();
        request.setAttribute(TokenRelayFilter.ATTR_RECHAZO, 403);

        interceptor.postHandle(request, response, new Object(), mv);

        assertEquals("acceso/403", mv.getViewName());
        assertEquals("/donante", mv.getModel().get("panel"));
        assertEquals(403, response.getStatus());
        assertEquals(false, session.isInvalid());
    }

    @Test
    void sinVistaNoHaceNada() {
        request.setAttribute(TokenRelayFilter.ATTR_RECHAZO, 401);

        interceptor.postHandle(request, response, new Object(), null);   // p. ej. un @ResponseBody

        assertEquals(200, response.getStatus());
    }
}
