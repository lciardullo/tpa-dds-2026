package ar.edu.utn.frba.service.publicacion;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class PublicacionInsigniaService {

  private final RestTemplate restTemplate = new RestTemplate();

  @Async
  public void publicarInsignia(
      String usuario,
      String insignia
  ) {

    try {

      String webhookUrl =
          "http://localhost:5678/webhook-test/publicar-insignia";

      Map<String, String> payload =
          new HashMap<>();

      payload.put(
          "usuario",
          usuario
      );

      payload.put(
          "insignia",
          insignia
      );

      restTemplate.postForObject(
          webhookUrl,
          payload,
          String.class
      );

      System.out.println(
          "Webhook enviado correctamente a n8n"
      );

    } catch (Exception e) {

      System.out.println(
          "Error enviando webhook a n8n"
      );

      e.printStackTrace();
    }
  }
}
