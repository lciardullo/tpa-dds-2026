package ar.edu.utn.frba.service.publicacion;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class PublicacionInsigniaService {

  private static final Pattern IMAGEN_DEL_PORTAL = Pattern.compile("/imagenes/[0-9a-f-]{36}\\.(jpg|png)");

  private final RestClient client;
  private final String webhookUrl;
  private final URI urlPublica;

  public PublicacionInsigniaService(RestClient client,
      @Value("${services.n8n.webhook-url}") String webhookUrl,
      @Value("${DONATRACK_PUBLIC_URL:https://donatrackutng23.com}") URI urlPublica) {
    this.client = client;
    this.webhookUrl = webhookUrl;
    this.urlPublica = urlPublica;
  }

  public void publicarInsignia(String usuario, String insignia) {
    publicarInsignia(usuario, insignia, null);
  }

  public void publicarInsignia(String usuario, String insignia, String rutaImagen) {
    if (usuario == null || usuario.isBlank() || insignia == null || insignia.isBlank()) {
      throw new IllegalArgumentException("Usuario e insignia son obligatorios");
    }
    var datos = new HashMap<String, String>(Map.of("usuario", usuario, "insignia", insignia));
    if (rutaImagen != null && IMAGEN_DEL_PORTAL.matcher(rutaImagen).matches()) {
      datos.put("imagenUrl", urlPublica.resolve(rutaImagen).toString());
    }
    Map<?, ?> respuesta = client.post().uri(webhookUrl)
        .body(datos)
        .retrieve().body(Map.class);
    if (respuesta == null || !"ok".equals(respuesta.get("status"))) {
      throw new RestClientException("n8n no confirmo la publicacion en Discord");
    }
  }
}
