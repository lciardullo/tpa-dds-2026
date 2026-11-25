package ar.edu.utn.frba;

import ar.edu.utn.frba.controller.PublicacionInsigniaController;
import ar.edu.utn.frba.config.PublicacionInsigniaConfig;
import ar.edu.utn.frba.service.publicacion.PublicacionInsigniaService;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PublicacionInsigniaHttpTest {
  private HttpServer n8n;
  private MockMvc mvc;
  private AnnotationConfigApplicationContext context;
  private int upstreamStatus;
  private String upstreamBody;
  private final AtomicReference<String> payload = new AtomicReference<>();

  @BeforeEach
  void preparar() throws Exception {
    upstreamStatus = 200;
    upstreamBody = "{\"status\":\"ok\"}";
    n8n = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    n8n.createContext("/webhook/publicar-insignia", exchange -> {
      payload.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
      byte[] response = upstreamBody.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      exchange.sendResponseHeaders(upstreamStatus, response.length);
      exchange.getResponseBody().write(response);
      exchange.close();
    });
    n8n.start();
    context = new AnnotationConfigApplicationContext();
    context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("test",
        Map.of("services.n8n.webhook-url",
            "http://127.0.0.1:" + n8n.getAddress().getPort() + "/webhook/publicar-insignia",
            "DONATRACK_PUBLIC_URL", "https://portal.example/")));
    context.register(PublicacionInsigniaConfig.class, PublicacionInsigniaService.class);
    context.refresh();
    var service = context.getBean(PublicacionInsigniaService.class);
    mvc = MockMvcBuilders.standaloneSetup(new PublicacionInsigniaController(service)).build();
  }

  @AfterEach
  void cerrar() {
    if (context != null) { context.close(); }
    n8n.stop(0);
  }

  @Test
  void confirmaEntregaYSerializaCaracteresEspeciales() throws Exception {
    mvc.perform(post("/publicaciones/insignia").contentType(MediaType.APPLICATION_JSON)
            .content("{\"usuario\":\"Ana \\\"A\\\"\",\"insignia\":\"Solidario\"}"))
        .andExpect(status().isOk())
        .andExpect(content().string("Publicacion enviada correctamente"));
    assertTrue(payload.get().contains("Ana \\\"A\\\""));
    assertTrue(payload.get().contains("Solidario"));
    assertFalse(payload.get().contains("imagenUrl"));
  }

  @Test
  void enviaLaUrlPublicaDeLaImagen() {
    String ruta = "/imagenes/01234567-89ab-cdef-0123-456789abcdef.png";
    context.getBean(PublicacionInsigniaService.class).publicarInsignia("Ana", "Solidario", ruta);
    assertTrue(payload.get().contains("\"imagenUrl\":\"https://portal.example" + ruta + "\""));
  }

  @Test
  void noConfirmaSiDiscordON8nFallan() throws Exception {
    upstreamStatus = 500;
    enviar().andExpect(status().isBadGateway());
  }

  @Test
  void noConfirmaSinRespuestaDelWorkflow() throws Exception {
    upstreamBody = "{}";
    enviar().andExpect(status().isBadGateway());
  }

  @Test
  void noConfirmaSiN8nEstaCaido() throws Exception {
    n8n.stop(0);
    enviar().andExpect(status().isBadGateway());
  }

  @Test
  void rechazaDatosVaciosSinEnviar() throws Exception {
    mvc.perform(post("/publicaciones/insignia").contentType(MediaType.APPLICATION_JSON)
            .content("{\"usuario\":\" \",\"insignia\":\"Solidario\"}"))
        .andExpect(status().isBadRequest());
    assertNull(payload.get());
  }

  private org.springframework.test.web.servlet.ResultActions enviar() throws Exception {
    return mvc.perform(post("/publicaciones/insignia").contentType(MediaType.APPLICATION_JSON)
        .content("{\"usuario\":\"Ana\",\"insignia\":\"Solidario\"}"));
  }
}
