package ar.edu.utn.frba.ddsi.donaTrack.domain;

import ar.edu.utn.frba.domain.enumeracion.TipoMedio;
import ar.edu.utn.frba.domain.notificacion.Destinatario;
import ar.edu.utn.frba.domain.medioContacto.MedioContacto;
import ar.edu.utn.frba.domain.notificacion.NotiSender;
import ar.edu.utn.frba.domain.notificacion.Notificacion;
import ar.edu.utn.frba.service.notificationService.imp.NotificationServiceImp;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

public class DominioNotificacionServiceTest {
    NotificationServiceSpy service;

    @Test
    @DisplayName("TEST: Crear notificacion guarda sus datos iniciales")
    void crearNotificacionGuardaSusDatosIniciales() {
        Destinatario destinatario = new Destinatario("1", "Lucas");
        MedioContacto medio = new MedioContacto(TipoMedio.EMAIL, "lucas@utn.com");

        Notificacion notificacion = new Notificacion(
            destinatario,
            "Tu donacion fue recibida",
            medio
        );

        assertSame(destinatario, notificacion.getDestinatario());
        assertSame(medio, notificacion.getMedio());
        assertEquals("Tu donacion fue recibida", notificacion.getMensaje());
        assertFalse(notificacion.getLeida());
        assertNotNull(notificacion.getFechaCreacion());
        assertNull(notificacion.getFechaHoraLeida());
    }

    @Test
    @DisplayName("TEST: NotiSender inicializa las estrategias para todos los medios")
    void notiSenderInicializaLasEstrategiasParaTodosLosMedios() {
        NotiSender notiSender = new NotiSender();

        assertNotNull(notiSender.getEstrategiasNotificacion().get(TipoMedio.EMAIL));
        assertNotNull(notiSender.getEstrategiasNotificacion().get(TipoMedio.TELEFONO));
        assertNotNull(notiSender.getEstrategiasNotificacion().get(TipoMedio.WHATSAPP));
    }

    @Test
    @DisplayName("TEST: Servicio resuelve mensaje de donante sin interaccion")
    void servicioResuelveMensajeDeDonanteSinInteraccion() {
        MedioContacto medio = new MedioContacto(TipoMedio.EMAIL, "lucas@utn.com");

        service.notificarPersonaDonanteVeinteDiasSinInteraccion("1", "Lucas", medio);

        assertEquals("1", service.idExterno);
        assertEquals("Lucas", service.nombre);
        assertEquals("Hola Lucas, pasaron 20 dias desde tu ultima interaccion.", service.mensaje);
        assertSame(medio, service.medioContacto);
        assertNotNull(service.notificacionEnviada);
    }

    @Test
    @DisplayName("TEST: Servicio resuelve mensaje de entidad beneficiaria con donacion asignada")
    void servicioResuelveMensajeDeEntidadBeneficiariaConDonacionAsignada() {
        MedioContacto medio = new MedioContacto(TipoMedio.EMAIL, "entidad@utn.com");

        service.notificarEntidadBeneficiariaSeAsignaDonacion("2", "Fundacion", medio);

        assertEquals("2", service.idExterno);
        assertEquals("Fundacion", service.nombre);
        assertEquals("Hola Fundacion, se te asigno una donacion.", service.mensaje);
        assertSame(medio, service.medioContacto);
        assertNotNull(service.notificacionEnviada);
    }

    @Test
    @DisplayName("TEST: Servicio resuelve mensaje de donante con donacion asignada")
    void servicioResuelveMensajeDeDonanteConDonacionAsignada() {
        MedioContacto medio = new MedioContacto(TipoMedio.TELEFONO, "1123456789");

        service.notificarPersonaDonanteAsignoDonacion("3", "Maria", medio);

        assertEquals("3", service.idExterno);
        assertEquals("Maria", service.nombre);
        assertEquals("Hola Maria, se te asigno una donacion.", service.mensaje);
        assertSame(medio, service.medioContacto);
        assertNotNull(service.notificacionEnviada);
    }

    @Test
    @DisplayName("TEST: Servicio resuelve mensaje de donante que cumplio mision")
    void servicioResuelveMensajeDeDonanteQueCumplioMision() {
        MedioContacto medio = new MedioContacto(TipoMedio.WHATSAPP, "1123456789");

        service.notificarPersonaDonanteCumpliMision("4", "Pedro", medio);

        assertEquals("4", service.idExterno);
        assertEquals("Pedro", service.nombre);
        assertEquals("Hola Pedro, cumpliste una nueva mision.", service.mensaje);
        assertSame(medio, service.medioContacto);
        assertNotNull(service.notificacionEnviada);
    }

    @Test
    @DisplayName("TEST: Servicio resuelve mensaje de donante que cambia de categoria")
    void servicioResuelveMensajeDeDonanteQueCambiaDeCategoria() {
        MedioContacto medio = new MedioContacto(TipoMedio.WHATSAPP, "1123456789");

        service.notificarPersonaDonanteCambioCategoria("5", "Ana", medio);

        assertEquals("5", service.idExterno);
        assertEquals("Ana", service.nombre);
        assertEquals("Hola Ana, cambiaste de categoria.", service.mensaje);
        assertSame(medio, service.medioContacto);
        assertNotNull(service.notificacionEnviada);
    }

    private static class NotificationServiceSpy extends NotificationServiceImp {
        private String idExterno;
        private String nombre;
        private String mensaje;
        private MedioContacto medioContacto;
        private Notificacion notificacionEnviada;

        public NotificationServiceSpy() {
            super();
        }

        @Override
        public Notificacion crearNotificacion(String idExterno, String nombre, String mensaje, MedioContacto medioContacto) {
            this.idExterno = idExterno;
            this.nombre = nombre;
            this.mensaje = mensaje;
            this.medioContacto = medioContacto;

            return new Notificacion(new Destinatario(idExterno, nombre), mensaje, medioContacto);
        }

        @Override
        public void enviarNotificacion(Notificacion notificacion) {
            this.notificacionEnviada = notificacion;
        }
    }
    @BeforeEach
    void setUp() {
        service = new NotificationServiceSpy();
    }
}
