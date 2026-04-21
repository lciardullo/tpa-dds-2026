package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.enumeracion.MEDIONOTIFICACION;
import ar.edu.utn.frba.domain.notificacion.Destinatario;
import ar.edu.utn.frba.domain.notificacion.Notificacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertSame;

public class DominioNotificacionServiceTest {

  @Test
  @DisplayName("TEST: Crear Notificacion y guardar sus datos")
  void crearNotificacionGuardaSusDatos() {
    Destinatario destinatario = new Destinatario(
        "Lucas",
        "lucas@utn.com",
        "1123456789"
    );

    Notificacion notificacion = new Notificacion(
        MEDIONOTIFICACION.EMAIL,
        "Tu donacion fue recibida",
        destinatario
    );

    assertEquals(MEDIONOTIFICACION.EMAIL, notificacion.getTipoMedio());
    assertEquals("Tu donacion fue recibida", notificacion.getMessage());
    assertSame(destinatario, notificacion.getDestinatario());
    assertEquals(false, notificacion.getLeido());
  }

  @Test
  @DisplayName("TEST: Modifica el estado de leido a True")
  void marcarComoLeidoCambiaElEstadoDeLaNotificacion() {
    Destinatario destinatario = new Destinatario(
        "Lucas",
        "lucas@utn.com",
        "1123456789"
    );
    Notificacion notificacion = new Notificacion(
        MEDIONOTIFICACION.WHATSAPP,
        "Tenes una nueva actualizacion",
        destinatario
    );

    notificacion.marcarComoLeido();

    assertEquals(true, notificacion.getLeido());
  }

  @Test
  @DisplayName("TEST: Verifico excepcion cuando no hay mail")
  void enviarMailSinMailDelDestinatarioLanzaExcepcion() {
    NotificacionServiceTestDouble notificacionService = new NotificacionServiceTestDouble();
    Destinatario destinatario = new Destinatario(
        "Christian",
        null,
        "11987654321"
    );
    Notificacion notificacion = new Notificacion(
        MEDIONOTIFICACION.EMAIL,
        "Tenes una nueva notificacion",
        destinatario
    );

    IllegalStateException exception = assertThrows(
        IllegalStateException.class,
        () -> notificacionService.enviar(notificacion)
    );

    assertEquals("El destinatario no tiene mail", exception.getMessage());
  }

  @Test
  @DisplayName("TEST: Verifico excepcion cuando no hay telefono(SMS)")
  void enviarSmsSinTelefonoDelDestinatarioLanzaExcepcion() {
    NotificacionServiceTestDouble notificacionService = new NotificacionServiceTestDouble();
    Destinatario destinatario = new Destinatario(
        "Christian",
        "christian@utn.com",
        null
    );
    Notificacion notificacion = new Notificacion(
        MEDIONOTIFICACION.SMS,
        "Tenes una nueva notificacion",
        destinatario
    );

    IllegalStateException exception = assertThrows(
        IllegalStateException.class,
        () -> notificacionService.enviar(notificacion)
    );

    assertEquals("El destinatario no tiene telefono", exception.getMessage());
  }

  @Test
  @DisplayName("TEST: Verifico excepcion cuando no hay telefono(WP)")
  void enviarWhatsAppSinTelefonoDelDestinatarioLanzaExcepcion() {
    NotificacionServiceTestDouble notificacionService = new NotificacionServiceTestDouble();
    Destinatario destinatario = new Destinatario(
        "Christian",
        "christian@utn.com",
        null
    );
    Notificacion notificacion = new Notificacion(
        MEDIONOTIFICACION.WHATSAPP,
        "Tenes una nueva notificacion",
        destinatario
    );

    IllegalStateException exception = assertThrows(
        IllegalStateException.class,
        () -> notificacionService.enviar(notificacion)
    );

    assertEquals("El destinatario no tiene telefono", exception.getMessage());
  }

  private static class NotificacionServiceTestDouble {

    public void enviar(Notificacion notificacion) {
      // Esto lo haria el service.
      if (notificacion.getTipoMedio() == MEDIONOTIFICACION.EMAIL && destinatarioNoTieneMail(notificacion)) {
        throw new IllegalStateException("El destinatario no tiene mail");
      }
      if (requiereTelefono(notificacion) && destinatarioNoTieneTelefono(notificacion)) {
        throw new IllegalStateException("El destinatario no tiene telefono");
      }
    }

    private Boolean destinatarioNoTieneMail(Notificacion notificacion) {
      String mail = notificacion.getDestinatario().getMail();
      return mail == null || mail.isBlank();
    }

    private Boolean requiereTelefono(Notificacion notificacion) {
      return notificacion.getTipoMedio() == MEDIONOTIFICACION.SMS
          || notificacion.getTipoMedio() == MEDIONOTIFICACION.WHATSAPP;
    }

    private Boolean destinatarioNoTieneTelefono(Notificacion notificacion) {
      String telefono = notificacion.getDestinatario().getTelefono();
      return telefono == null || telefono.isBlank();
    }
  }
}
