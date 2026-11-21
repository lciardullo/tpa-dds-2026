package ar.edu.utn.frba.service.publicacion;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class PublicacionInsigniaService {

  private final RestClient client;
  private final String webhookUrl;

  public PublicacionInsigniaService(RestClient client,
      @Value("${services.n8n.webhook-url}") String webhookUrl) {
    this.client = client;
    this.webhookUrl = webhookUrl;
  }

  public void publicarInsignia(String usuario, String insignia) {
    if (usuario == null || usuario.isBlank() || insignia == null || insignia.isBlank()) {
      throw new IllegalArgumentException("Usuario e insignia son obligatorios");
    }
    Map<?, ?> respuesta = client.post().uri(webhookUrl)
        .body(Map.of("usuario", usuario, "insignia", insignia))
        .retrieve().body(Map.class);
    if (respuesta == null || !"ok".equals(respuesta.get("status"))) {
      throw new RestClientException("n8n no confirmo la publicacion en Discord");
    }
  }
}
