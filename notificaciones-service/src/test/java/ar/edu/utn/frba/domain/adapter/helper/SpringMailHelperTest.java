package ar.edu.utn.frba.domain.adapter.helper;

import jakarta.mail.Multipart;
import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import static org.junit.jupiter.api.Assertions.*;

class SpringMailHelperTest {
    private final SpringMailHelper helper = new SpringMailHelper();
    private final JavaMailSenderImpl sender = new JavaMailSenderImpl();

    @Test
    void reemplazaElComprobanteAnteriorPorUnEnlaceAlPortalPublico() throws Exception {
        String detalle = "Hola <Lucas>, tu donación fue entregada. Camión: AB123CD.";
        var correo = helper.correoConComprobante(mensaje(detalle
                        + " Comprobante: http://donatrackutng23/donante/donaciones#donacion-15"),
                "https://donatrackutng23.com/", sender).orElseThrow();
        correo.saveChanges();

        var cuerpo = (Multipart) correo.getContent();
        var relacionado = (Multipart) cuerpo.getBodyPart(0).getContent();
        var alternativas = (Multipart) relacionado.getBodyPart(0).getContent();
        assertEquals(detalle + "\n\nVer mis donaciones: https://donatrackutng23.com/donante/donaciones",
                alternativas.getBodyPart(0).getContent());
        assertEquals("<p>Hola &lt;Lucas&gt;, tu donación fue entregada. Camión: AB123CD.</p>"
                        + "<p><a href=\"https://donatrackutng23.com/donante/donaciones\">Ver mis donaciones</a></p>",
                alternativas.getBodyPart(1).getContent());
    }

    @Test
    void conservaElCorreoDeTextoParaOtrosAvisos() {
        assertTrue(helper.correoConComprobante(mensaje("Seguí tu entrega en https://portal.test/rutas/15/seguimiento"),
                "https://portal.test", sender).isEmpty());
    }

    private SimpleMailMessage mensaje(String texto) {
        var mensaje = new SimpleMailMessage();
        mensaje.setFrom("avisos@example.test");
        mensaje.setTo("lucas@example.test");
        mensaje.setSubject("DonaTrack");
        mensaje.setText(texto);
        return mensaje;
    }
}
